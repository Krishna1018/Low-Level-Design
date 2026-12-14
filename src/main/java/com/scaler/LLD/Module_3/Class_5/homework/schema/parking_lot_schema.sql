-- Parking lot schema (SQLite). Run:  sqlite3 :memory: < parking_lot_schema.sql
--
-- Mapping rules used:
--   * each entity becomes a table, with an id primary key
--   * primitive and enum fields become columns (enums as TEXT with a CHECK on the allowed values)
--   * a reference to one other entity becomes a foreign key column
--   * a List<Entity> (one-to-many) becomes a foreign key on the OTHER table: floors.parking_lot_id
--   * a List<value> (e.g. List<VehicleType>) becomes its own table, one row per value
--   * many-to-many becomes a mapping table (gate_shifts)

PRAGMA foreign_keys = ON;

-- ============ Part 1: ParkingLot -> Floor -> ParkingSpot ============

CREATE TABLE parking_lots (
    id                        INTEGER PRIMARY KEY,
    name                      TEXT NOT NULL,
    status                    TEXT NOT NULL CHECK (status IN ('OPEN', 'CLOSED')),
    -- which algorithm is configured, by name: the behaviour itself is code, not data
    slot_strategy             TEXT NOT NULL,
    fee_strategy              TEXT NOT NULL
);

-- allowedVehicles: List<VehicleType>. A column holds one value, so: one row per allowed type.
CREATE TABLE allowed_vehicles (
    parking_lot_id  INTEGER NOT NULL REFERENCES parking_lots(id),
    vehicle_type    TEXT NOT NULL CHECK (vehicle_type IN ('BIKE', 'CAR', 'TRUCK')),
    PRIMARY KEY (parking_lot_id, vehicle_type)
);

-- ParkingLot.floors (1 -> many) is stored HERE, as parking_lot_id: a lot row can't hold a list.
CREATE TABLE floors (
    id              INTEGER PRIMARY KEY,
    parking_lot_id  INTEGER NOT NULL REFERENCES parking_lots(id),
    floor_name      TEXT NOT NULL,
    status          TEXT NOT NULL CHECK (status IN ('OPEN', 'CLOSED')),
    UNIQUE (parking_lot_id, floor_name)
);

-- Floor.spots AND ParkingSpot.floor are the same relationship: one floor_id column stores both.
CREATE TABLE parking_spots (
    id            INTEGER PRIMARY KEY,
    floor_id      INTEGER NOT NULL REFERENCES floors(id),
    name          TEXT NOT NULL,
    status        TEXT NOT NULL CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'OUT_OF_SERVICE')),
    vehicle_type  TEXT NOT NULL CHECK (vehicle_type IN ('BIKE', 'CAR', 'TRUCK')),
    UNIQUE (floor_id, name)
);

-- ============ Part 2: the rest of the design ============

-- User = gate operator (staff).
CREATE TABLE users (
    id           INTEGER PRIMARY KEY,
    name         TEXT NOT NULL,
    shift_start  TEXT,
    shift_end    TEXT
);

CREATE TABLE gates (
    id              INTEGER PRIMARY KEY,
    parking_lot_id  INTEGER NOT NULL REFERENCES parking_lots(id),
    name            TEXT NOT NULL,
    gate_type       TEXT NOT NULL CHECK (gate_type IN ('ENTRY', 'EXIT')),
    operator_id     INTEGER REFERENCES users(id),          -- who is on duty NOW
    UNIQUE (parking_lot_id, name)
);

CREATE TABLE vehicles (
    id            INTEGER PRIMARY KEY,
    plate         TEXT NOT NULL UNIQUE,
    owner         TEXT,
    vehicle_type  TEXT NOT NULL CHECK (vehicle_type IN ('BIKE', 'CAR', 'TRUCK'))
);

-- Token.floor isn't a column: it's spot -> floor, one join away (and a copy could disagree).
-- Token.operator IS a column: the gate's operator changes every shift, so it must be recorded.
CREATE TABLE tokens (
    id             INTEGER PRIMARY KEY,
    token_number   TEXT NOT NULL UNIQUE,
    entry_time     TEXT NOT NULL,
    spot_id        INTEGER NOT NULL REFERENCES parking_spots(id),
    vehicle_id     INTEGER NOT NULL REFERENCES vehicles(id),
    operator_id    INTEGER NOT NULL REFERENCES users(id),
    entry_gate_id  INTEGER NOT NULL REFERENCES gates(id)
);

-- One bill per token: UNIQUE(token_id).
CREATE TABLE bills (
    id            INTEGER PRIMARY KEY,
    bill_number   TEXT NOT NULL UNIQUE,
    token_id      INTEGER NOT NULL UNIQUE REFERENCES tokens(id),
    exit_time     TEXT NOT NULL,
    amount        INTEGER NOT NULL CHECK (amount >= 0),
    exit_gate_id  INTEGER NOT NULL REFERENCES gates(id)
);

-- Bill.payments (1 -> many, partial payments) is stored here, as bill_id.
CREATE TABLE payments (
    id          INTEGER PRIMARY KEY,
    payment_id  TEXT NOT NULL UNIQUE,
    bill_id     INTEGER NOT NULL REFERENCES bills(id),
    status      TEXT NOT NULL CHECK (status IN ('SUCCESS', 'FAILED')),
    amount      INTEGER NOT NULL CHECK (amount > 0),
    mode        TEXT NOT NULL CHECK (mode IN ('CASH', 'UPI')),
    paid_by     TEXT
);

-- ============ Part 3 (Quiz 3): shift history, many-to-many ============
-- A gate has many operators over time and an operator works many gates: a mapping table.
-- The key can't be just (gate_id, operator_id): the same person works the same gate on many shifts.
CREATE TABLE gate_shifts (
    id           INTEGER PRIMARY KEY,
    gate_id      INTEGER NOT NULL REFERENCES gates(id),
    operator_id  INTEGER NOT NULL REFERENCES users(id),
    shift_start  TEXT NOT NULL,
    shift_end    TEXT,
    UNIQUE (gate_id, shift_start)                          -- one operator per gate per shift
);

-- ============ Sample data (the lot used by the Java demos) ============

INSERT INTO parking_lots VALUES (1, 'City Centre Parking', 'OPEN', 'NearestSpotStrategy', 'HourlyRateStrategy');
INSERT INTO allowed_vehicles VALUES (1, 'BIKE'), (1, 'CAR'), (1, 'TRUCK');
INSERT INTO floors VALUES (1, 1, 'Ground', 'OPEN'), (2, 1, 'First', 'OPEN');
INSERT INTO parking_spots VALUES
    (1, 1, 'B1', 'AVAILABLE', 'BIKE'), (2, 1, 'B2', 'AVAILABLE', 'BIKE'),
    (3, 1, 'C1', 'OCCUPIED', 'CAR'),   (4, 1, 'C2', 'AVAILABLE', 'CAR'),
    (5, 1, 'C3', 'AVAILABLE', 'CAR'),  (6, 1, 'T1', 'AVAILABLE', 'TRUCK'),
    (7, 2, 'C4', 'AVAILABLE', 'CAR'),  (8, 2, 'C5', 'AVAILABLE', 'CAR'),
    (9, 2, 'C6', 'AVAILABLE', 'CAR'),  (10, 2, 'T2', 'AVAILABLE', 'TRUCK');
INSERT INTO users VALUES (1, 'Ravi', '08:00', '16:00'), (2, 'Meena', '08:00', '16:00'), (3, 'Arjun', '08:00', '16:00');
INSERT INTO gates VALUES (1, 1, 'E1', 'ENTRY', 1), (2, 1, 'E2', 'ENTRY', 3), (3, 1, 'X1', 'EXIT', 2);
INSERT INTO vehicles VALUES (1, 'KA-01-1111', 'Asha', 'CAR');
INSERT INTO tokens VALUES (1, 'T-001', '2026-12-14 10:00', 3, 1, 1, 1);
INSERT INTO bills VALUES (1, 'B-001', 1, '2026-12-14 12:40', 60, 3);
INSERT INTO payments VALUES (1, 'P-001', 1, 'SUCCESS', 20, 'CASH', 'Asha'), (2, 'P-002', 1, 'SUCCESS', 40, 'UPI', 'asha@upi');
INSERT INTO gate_shifts VALUES
    (1, 1, 1, '2026-12-14 08:00', '2026-12-14 16:00'),
    (2, 1, 3, '2026-12-14 16:00', NULL),
    (3, 3, 2, '2026-12-14 08:00', '2026-12-14 16:00'),
    (4, 1, 1, '2026-12-15 08:00', NULL);

-- ============ Queries ============
.mode column
.headers on

SELECT '1. Free spots per floor and type' AS query;
SELECT f.floor_name, s.vehicle_type, COUNT(*) AS free
FROM parking_spots s JOIN floors f ON f.id = s.floor_id
WHERE s.status = 'AVAILABLE'
GROUP BY f.floor_name, s.vehicle_type ORDER BY f.id, s.vehicle_type;

SELECT '2. Where is token T-001''s car? (spot -> floor join)' AS query;
SELECT t.token_number, v.plate, s.name AS spot, f.floor_name
FROM tokens t JOIN vehicles v ON v.id = t.vehicle_id
JOIN parking_spots s ON s.id = t.spot_id JOIN floors f ON f.id = s.floor_id;

SELECT '3. Bill B-001: amount, paid, due (partial payments)' AS query;
SELECT b.bill_number, b.amount, SUM(p.amount) AS paid, b.amount - SUM(p.amount) AS due
FROM bills b JOIN payments p ON p.bill_id = b.id AND p.status = 'SUCCESS' GROUP BY b.id;

SELECT '4. Quiz 2: lot of token T-001''s entry gate (joined)' AS query;
SELECT t.token_number, g.name AS entry_gate, l.name AS parking_lot
FROM tokens t JOIN gates g ON g.id = t.entry_gate_id JOIN parking_lots l ON l.id = g.parking_lot_id;

SELECT '5. Quiz 3: everyone who has worked gate E1' AS query;
SELECT g.name AS gate, u.name AS operator, gs.shift_start, gs.shift_end
FROM gate_shifts gs JOIN gates g ON g.id = gs.gate_id JOIN users u ON u.id = gs.operator_id
WHERE g.name = 'E1' ORDER BY gs.shift_start;

-- ============ These must FAIL: each prints a constraint error ============
SELECT '6. Expected failures: FK, UNIQUE, CHECK, UNIQUE, UNIQUE' AS query;
INSERT INTO parking_spots VALUES (11, 99, 'Z1', 'AVAILABLE', 'CAR');      -- floor 99 doesn't exist
INSERT INTO parking_spots VALUES (12, 1, 'C1', 'AVAILABLE', 'CAR');       -- C1 already exists on Ground
INSERT INTO parking_spots VALUES (13, 1, 'S1', 'AVAILABLE', 'SUV');       -- not a vehicle type
INSERT INTO bills VALUES (2, 'B-002', 1, '2026-12-14 13:00', 0, 3);       -- token T-001 already has a bill
INSERT INTO gate_shifts VALUES (5, 1, 3, '2026-12-14 08:00', NULL);       -- E1 already staffed at 08:00
