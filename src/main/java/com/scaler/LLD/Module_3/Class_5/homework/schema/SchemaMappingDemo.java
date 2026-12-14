package com.scaler.LLD.Module_3.Class_5.homework.schema;

import com.scaler.LLD.Module_3.Class_5.SampleLot;
import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.List;

/**
 * Homework (schema for ParkingLot -> Floor -> ParkingSpot): turns the in-memory objects into the rows
 * of parking_lot_schema.sql, one rule at a time. The printed INSERTs load into that schema as-is.
 */
public class SchemaMappingDemo {
    public static void main(String[] args) {
        SampleLot sample = new SampleLot();
        ParkingLot lot = sample.lot;

        System.out.println("=== 1. How each field is stored ===");
        String[][] rules = {
                {"ParkingLot.name, status", "columns of parking_lots (primitive / enum)"},
                {"ParkingLot.slot/feeCalculationStrategy", "a name column: behaviour is code, only the choice is data"},
                {"ParkingLot.allowedVehicles (List<enum>)", "table allowed_vehicles, one row per type"},
                {"ParkingLot.floors (List<Floor>)", "NO column on parking_lots: floors.parking_lot_id instead"},
                {"Floor.spots + ParkingSpot.floor", "one column, parking_spots.floor_id, stores both directions"},
        };
        for (String[] rule : rules) {
            System.out.printf("  %-42s -> %s%n", rule[0], rule[1]);
        }

        System.out.println("\n=== 2. The rows, generated from the objects ===");
        int lotId = 1;
        System.out.printf("  INSERT INTO parking_lots VALUES (%d, '%s', '%s', '%s', '%s');%n", lotId, lot.getName(),
                lot.getStatus(), lot.getSlotAssignmentStrategy().getClass().getSimpleName(),
                lot.getFeeCalculationStrategy().getClass().getSimpleName());
        for (VehicleType type : lot.getAllowedVehicles()) {
            System.out.printf("  INSERT INTO allowed_vehicles VALUES (%d, '%s');%n", lotId, type);
        }
        int floorId = 0, spotId = 0;
        for (Floor floor : lot.getFloors()) {
            floorId++;
            System.out.printf("  INSERT INTO floors VALUES (%d, %d, '%s', '%s');%n", floorId, lotId, floor.getFloorName(), floor.getStatus());
            for (ParkingSpot spot : floor.getSpots()) {
                spotId++;
                System.out.printf("  INSERT INTO parking_spots VALUES (%d, %d, '%s', '%s', '%s');%n", spotId, floorId,
                        spot.getName(), spot.getStatus(), spot.getVehicleType());
            }
        }

        System.out.println("\n=== 3. An object graph that can't be stored ===");
        Floor annex = new Floor("Annex");
        annex.addSpot("A1", VehicleType.CAR);
        List<Floor> savedFloors = lot.getFloors();
        if (!savedFloors.contains(annex)) {
            System.out.println("  floor 'Annex' was never added to a lot: its parking_lot_id would be NULL,");
            System.out.println("  which the NOT NULL foreign key rejects -- and spot A1 has no floor row to point to.");
        }
    }
}
