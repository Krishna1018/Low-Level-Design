package com.scaler.LLD.Module_3.Class_5.model;

import com.scaler.LLD.Module_3.Class_5.model.enums.FloorStatus;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A floor owns its spots (composition: Floor ◆── ParkingSpot). The floor creates them, which is also
 * where the spot's back-reference to its floor is set -- one place, so the two sides can't disagree.
 */
public class Floor {
    private final String floorName;
    private final List<ParkingSpot> spots = new ArrayList<>();
    private FloorStatus status = FloorStatus.OPEN;

    public Floor(String floorName) {
        this.floorName = floorName;
    }

    public ParkingSpot addSpot(String name, VehicleType vehicleType) {
        ParkingSpot spot = new ParkingSpot(name, vehicleType, this);
        spots.add(spot);
        return spot;
    }

    public long countAvailable(VehicleType type) {
        return spots.stream().filter(s -> s.isAvailableFor(type)).count();
    }

    public boolean isOpen() {
        return status == FloorStatus.OPEN;
    }

    public String getFloorName() {
        return floorName;
    }

    public List<ParkingSpot> getSpots() {
        return Collections.unmodifiableList(spots);
    }

    public FloorStatus getStatus() {
        return status;
    }

    public void setStatus(FloorStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return floorName;
    }
}
