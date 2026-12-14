package com.scaler.LLD.Module_3.Class_5.strategy.slot;

import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.Optional;

/**
 * The normal-day choice: the first free spot of the right type, from the ground floor up, so the
 * driver parks as close to the entrance as possible. On a busy day this sends every car to the same
 * floor and ramp first.
 */
public class NearestSpotStrategy implements SlotAssignmentStrategy {
    @Override
    public Optional<ParkingSpot> assignSlot(ParkingLot parkingLot, VehicleType vehicleType, Gate entryGate) {
        for (Floor floor : parkingLot.getFloors()) {
            if (!floor.isOpen()) {
                continue;
            }
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.isAvailableFor(vehicleType)) {
                    return Optional.of(spot);
                }
            }
        }
        return Optional.empty();
    }
}
