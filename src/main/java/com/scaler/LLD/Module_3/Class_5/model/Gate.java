package com.scaler.LLD.Module_3.Class_5.model;

import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;

/** An entry or exit gate, with the operator currently on shift there (it changes between shifts). */
public class Gate {
    private final String name;
    private final GateType gateType;
    private User operator;

    public Gate(String name, GateType gateType, User operator) {
        this.name = name;
        this.gateType = gateType;
        this.operator = operator;
    }

    public String getName() {
        return name;
    }

    public GateType getGateType() {
        return gateType;
    }

    public User getOperator() {
        return operator;
    }

    public void setOperator(User operator) {
        this.operator = operator;
    }

    @Override
    public String toString() {
        return name + " (" + gateType + ")";
    }
}
