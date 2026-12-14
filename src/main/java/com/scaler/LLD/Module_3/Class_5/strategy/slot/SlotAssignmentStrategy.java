package com.scaler.LLD.Module_3.Class_5.strategy.slot;

import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.Optional;

/**
 * How the entry gate picks a spot. Every strategy must respect the exact-type rule (a vehicle only
 * gets a spot of its own type) and skip closed floors; they differ in WHICH free spot they pick.
 * Empty result = no free spot of that type, and the vehicle is turned away.
 */
public interface SlotAssignmentStrategy {
    Optional<ParkingSpot> assignSlot(ParkingLot parkingLot, VehicleType vehicleType, Gate entryGate);
}
