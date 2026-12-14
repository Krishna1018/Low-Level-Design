package com.scaler.LLD.Module_3.Class_5.model;

import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;
import com.scaler.LLD.Module_3.Class_5.model.enums.ParkingLotStatus;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;
import com.scaler.LLD.Module_3.Class_5.strategy.fee.FeeCalculationStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.SlotAssignmentStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * The parking lot: floors and gates (both composition), the vehicle types it accepts, and two
 * strategies that can be swapped while it runs -- how spots are assigned and how fees are calculated.
 * Built with a Builder that refuses a lot that couldn't work (no floors, no entry or no exit gate).
 */
public class ParkingLot {
    private final String name;
    private final List<Floor> floors;
    private final List<Gate> gates;
    private FeeCalculationStrategy feeCalculationStrategy;
    private SlotAssignmentStrategy slotAssignmentStrategy;
    private ParkingLotStatus status;
    private final List<VehicleType> allowedVehicles;

    private ParkingLot(Builder builder) {
        this.name = builder.name;
        this.floors = List.copyOf(builder.floors);
        this.gates = List.copyOf(builder.gates);
        this.feeCalculationStrategy = builder.feeCalculationStrategy;
        this.slotAssignmentStrategy = builder.slotAssignmentStrategy;
        this.allowedVehicles = List.copyOf(builder.allowedVehicles);
        this.status = ParkingLotStatus.OPEN;
    }

    public static Builder getBuilder() {
        return new Builder();
    }

    public boolean isAllowed(VehicleType type) {
        return allowedVehicles.contains(type);
    }

    public boolean hasGate(Gate gate) {
        return gates.contains(gate);
    }

    public long countAvailable(VehicleType type) {
        return floors.stream().filter(Floor::isOpen).mapToLong(f -> f.countAvailable(type)).sum();
    }

    public String getName() {
        return name;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public List<Gate> getGates() {
        return gates;
    }

    public FeeCalculationStrategy getFeeCalculationStrategy() {
        return feeCalculationStrategy;
    }

    public void setFeeCalculationStrategy(FeeCalculationStrategy feeCalculationStrategy) {
        this.feeCalculationStrategy = feeCalculationStrategy;
    }

    public SlotAssignmentStrategy getSlotAssignmentStrategy() {
        return slotAssignmentStrategy;
    }

    public void setSlotAssignmentStrategy(SlotAssignmentStrategy slotAssignmentStrategy) {
        this.slotAssignmentStrategy = slotAssignmentStrategy;
    }

    public ParkingLotStatus getStatus() {
        return status;
    }

    public void setStatus(ParkingLotStatus status) {
        this.status = status;
    }

    public List<VehicleType> getAllowedVehicles() {
        return allowedVehicles;
    }

    public static class Builder {
        private String name;
        private final List<Floor> floors = new ArrayList<>();
        private final List<Gate> gates = new ArrayList<>();
        private FeeCalculationStrategy feeCalculationStrategy;
        private SlotAssignmentStrategy slotAssignmentStrategy;
        private final List<VehicleType> allowedVehicles = new ArrayList<>();

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder addFloor(Floor floor) {
            floors.add(floor);
            return this;
        }

        public Builder addGate(Gate gate) {
            gates.add(gate);
            return this;
        }

        public Builder setFeeCalculationStrategy(FeeCalculationStrategy strategy) {
            this.feeCalculationStrategy = strategy;
            return this;
        }

        public Builder setSlotAssignmentStrategy(SlotAssignmentStrategy strategy) {
            this.slotAssignmentStrategy = strategy;
            return this;
        }

        public Builder allow(VehicleType... types) {
            for (VehicleType type : types) {
                if (!allowedVehicles.contains(type)) {
                    allowedVehicles.add(type);
                }
            }
            return this;
        }

        public ParkingLot build() {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("a parking lot needs a name");
            }
            if (floors.isEmpty()) {
                throw new IllegalArgumentException("a parking lot needs at least one floor");
            }
            if (gates.stream().noneMatch(g -> g.getGateType() == GateType.ENTRY)
                    || gates.stream().noneMatch(g -> g.getGateType() == GateType.EXIT)) {
                throw new IllegalArgumentException("a parking lot needs at least one ENTRY and one EXIT gate");
            }
            if (feeCalculationStrategy == null || slotAssignmentStrategy == null) {
                throw new IllegalArgumentException("both strategies must be set");
            }
            if (allowedVehicles.isEmpty()) {
                throw new IllegalArgumentException("allow at least one vehicle type");
            }
            return new ParkingLot(this);
        }
    }
}
