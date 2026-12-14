package com.scaler.LLD.Module_3.Class_5.service;

import com.scaler.LLD.Module_3.Class_5.model.Bill;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Exit: the driver hands back the token at an exit gate and gets a bill. The fee comes from the lot's
 * FeeCalculationStrategy; the spot is freed, since the vehicle has left it. A token works only once.
 */
public class BillService {
    private final Clock clock;
    private final TokenService tokenService;
    private final Map<String, Bill> billsByToken = new HashMap<>();
    private final Map<String, Bill> bills = new HashMap<>();
    private int nextBill = 1;

    public BillService(Clock clock, TokenService tokenService) {
        this.clock = clock;
        this.tokenService = tokenService;
    }

    public Bill generateBill(ParkingLot lot, String tokenNumber, Gate exitGate) {
        if (!lot.hasGate(exitGate)) {
            throw new IllegalArgumentException(exitGate.getName() + " is not a gate of " + lot.getName());
        }
        if (exitGate.getGateType() != GateType.EXIT) {
            throw new IllegalArgumentException("exit can't happen via an entry gate (" + exitGate.getName() + ")");
        }
        Token token = tokenService.getToken(tokenNumber);
        Bill existing = billsByToken.get(tokenNumber);
        if (existing != null) {
            throw new IllegalStateException("token " + tokenNumber + " was already used to exit (" + existing.getBillNumber() + ")");
        }
        LocalDateTime exitTime = LocalDateTime.now(clock);
        int amount = lot.getFeeCalculationStrategy().calculateFee(token, exitTime);
        token.getAssignedSlot().free();
        tokenService.vehicleLeft(token);
        Bill bill = new Bill(String.format("B-%03d", nextBill++), token, exitTime, amount, exitGate);
        billsByToken.put(tokenNumber, bill);
        bills.put(bill.getBillNumber(), bill);
        return bill;
    }

    public Bill getBill(String billNumber) {
        Bill bill = bills.get(billNumber);
        if (bill == null) {
            throw new IllegalArgumentException("unknown bill " + billNumber);
        }
        return bill;
    }
}
