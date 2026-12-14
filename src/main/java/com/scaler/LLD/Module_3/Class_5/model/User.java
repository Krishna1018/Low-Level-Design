package com.scaler.LLD.Module_3.Class_5.model;

import java.time.LocalDateTime;

/** A gate operator (staff), with the current shift. The driver who pays is not a User here. */
public class User {
    private final String name;
    private final LocalDateTime shiftStart;
    private final LocalDateTime shiftEnd;

    public User(String name, LocalDateTime shiftStart, LocalDateTime shiftEnd) {
        this.name = name;
        this.shiftStart = shiftStart;
        this.shiftEnd = shiftEnd;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getShiftStart() {
        return shiftStart;
    }

    public LocalDateTime getShiftEnd() {
        return shiftEnd;
    }

    @Override
    public String toString() {
        return name;
    }
}
