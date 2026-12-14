package com.scaler.LLD.Module_3.Class_5.model;

import java.time.LocalDateTime;

/**
 * Issued at the entry gate, with the spot already assigned. `floor` repeats assignedSlot.getFloor()
 * (handy, but derivable). `operator` is a snapshot of who was on duty at entry: the gate's operator
 * changes with every shift, so it couldn't be looked up later.
 */
public class Token {
    private final String tokenNumber;
    private final LocalDateTime entryTime;
    private final ParkingSpot assignedSlot;
    private final Vehicle assignedVehicle;
    private final Floor floor;
    private final User operator;
    private final Gate entryGate;

    public Token(String tokenNumber, LocalDateTime entryTime, ParkingSpot assignedSlot, Vehicle assignedVehicle,
                 User operator, Gate entryGate) {
        this.tokenNumber = tokenNumber;
        this.entryTime = entryTime;
        this.assignedSlot = assignedSlot;
        this.assignedVehicle = assignedVehicle;
        this.floor = assignedSlot.getFloor();
        this.operator = operator;
        this.entryGate = entryGate;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public ParkingSpot getAssignedSlot() {
        return assignedSlot;
    }

    public Vehicle getAssignedVehicle() {
        return assignedVehicle;
    }

    public Floor getFloor() {
        return floor;
    }

    public User getOperator() {
        return operator;
    }

    public Gate getEntryGate() {
        return entryGate;
    }

    @Override
    public String toString() {
        return tokenNumber + ": " + assignedVehicle + " -> spot " + assignedSlot.getName() + " on " + floor
                + ", entered " + entryTime.toLocalTime() + " at " + entryGate.getName() + " (operator " + operator + ")";
    }
}
