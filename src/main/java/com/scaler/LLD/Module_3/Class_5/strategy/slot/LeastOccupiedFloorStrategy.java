package com.scaler.LLD.Module_3.Class_5.strategy.slot;

import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.Comparator;
import java.util.Optional;

/**
 * The busy-day choice: send the vehicle to the open floor with the MOST free spots of its type, so
 * arrivals spread across floors (and ramps) instead of queueing for the ground floor.
 * Ties go to the lower floor.
 */
public class LeastOccupiedFloorStrategy implements SlotAssignmentStrategy {
    @Override
    public Optional<ParkingSpot> assignSlot(ParkingLot parkingLot, VehicleType vehicleType, Gate entryGate) {
        return parkingLot.getFloors().stream()
                .filter(Floor::isOpen)
                .filter(f -> f.countAvailable(vehicleType) > 0)
                .max(Comparator.comparingLong((Floor f) -> f.countAvailable(vehicleType))
                        .thenComparing(f -> -parkingLot.getFloors().indexOf(f)))
                .flatMap(f -> f.getSpots().stream().filter(s -> s.isAvailableFor(vehicleType)).findFirst());
    }
}
