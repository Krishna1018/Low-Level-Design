package com.scaler.LLD.Module_3.Class_5.model;

import com.scaler.LLD.Module_3.Class_5.model.enums.ParkingSpotStatus;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

/**
 * One parking spot, for exactly one vehicle type. It keeps a reference back to its Floor (the
 * bidirectional relationship): finding a spot's floor is then one step instead of a search through
 * every floor. Spots are created only by Floor.addSpot(), so both sides of the link always agree.
 */
public class ParkingSpot {
    private final String name;
    private ParkingSpotStatus status;
    private final VehicleType vehicleType;
    private final Floor floor;

    ParkingSpot(String name, VehicleType vehicleType, Floor floor) {
        this.name = name;
        this.vehicleType = vehicleType;
        this.floor = floor;
        this.status = ParkingSpotStatus.AVAILABLE;
    }

    public boolean isAvailableFor(VehicleType type) {
        return status == ParkingSpotStatus.AVAILABLE && vehicleType == type;
    }

    public void occupy() {
        if (status != ParkingSpotStatus.AVAILABLE) {
            throw new IllegalStateException("spot " + name + " is " + status);
        }
        status = ParkingSpotStatus.OCCUPIED;
    }

    public void free() {
        if (status != ParkingSpotStatus.OCCUPIED) {
            throw new IllegalStateException("spot " + name + " is " + status + ", not OCCUPIED");
        }
        status = ParkingSpotStatus.AVAILABLE;
    }

    public void setStatus(ParkingSpotStatus status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public ParkingSpotStatus getStatus() {
        return status;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public Floor getFloor() {
        return floor;
    }

    @Override
    public String toString() {
        return name + " (" + vehicleType + ", " + floor.getFloorName() + ")";
    }
}
