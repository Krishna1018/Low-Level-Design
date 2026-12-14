package com.scaler.LLD.Module_3.Class_5.service;

import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.Vehicle;
import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;
import com.scaler.LLD.Module_3.Class_5.model.enums.ParkingLotStatus;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Entry: checks the gate and the vehicle, asks the lot's SlotAssignmentStrategy for a spot of the
 * exact type, occupies it, and issues the token. Data lives in memory (no persistence in this design).
 */
public class TokenService {
    private final Clock clock;
    private final Map<String, Token> tokens = new HashMap<>();
    private final Set<String> parkedPlates = new HashSet<>();
    private int nextToken = 1;

    public TokenService(Clock clock) {
        this.clock = clock;
    }

    public Token issueToken(ParkingLot lot, Vehicle vehicle, Gate entryGate) {
        if (lot.getStatus() != ParkingLotStatus.OPEN) {
            throw new IllegalStateException(lot.getName() + " is " + lot.getStatus());
        }
        if (!lot.hasGate(entryGate)) {
            throw new IllegalArgumentException(entryGate.getName() + " is not a gate of " + lot.getName());
        }
        if (entryGate.getGateType() != GateType.ENTRY) {
            throw new IllegalArgumentException("entry can't happen via an exit gate (" + entryGate.getName() + ")");
        }
        VehicleType type = vehicle.getVehicleType();
        if (!lot.isAllowed(type)) {
            throw new IllegalArgumentException(lot.getName() + " doesn't accept " + type);
        }
        if (parkedPlates.contains(vehicle.getPlate())) {
            throw new IllegalStateException(vehicle.getPlate() + " is already parked");
        }
        ParkingSpot spot = lot.getSlotAssignmentStrategy().assignSlot(lot, type, entryGate)
                .orElseThrow(() -> new IllegalStateException("no free " + type + " spot: " + vehicle.getPlate() + " is turned away"));
        spot.occupy();
        Token token = new Token(String.format("T-%03d", nextToken++), LocalDateTime.now(clock), spot, vehicle,
                entryGate.getOperator(), entryGate);
        tokens.put(token.getTokenNumber(), token);
        parkedPlates.add(vehicle.getPlate());
        return token;
    }

    public Token getToken(String tokenNumber) {
        Token token = tokens.get(tokenNumber);
        if (token == null) {
            throw new IllegalArgumentException("unknown token " + tokenNumber);
        }
        return token;
    }

    void vehicleLeft(Token token) {
        parkedPlates.remove(token.getAssignedVehicle().getPlate());
    }
}
