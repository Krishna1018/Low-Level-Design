package com.scaler.LLD.Module_3.Class_5.controller;

import com.scaler.LLD.Module_3.Class_5.model.Bill;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.Payment;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.Vehicle;
import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentMode;
import com.scaler.LLD.Module_3.Class_5.service.BillService;
import com.scaler.LLD.Module_3.Class_5.service.PaymentService;
import com.scaler.LLD.Module_3.Class_5.service.TokenService;

/** The client (here, a hard-coded main) talks only to the controller; the services do the work. */
public class ParkingLotController {
    private final ParkingLot parkingLot;
    private final TokenService tokenService;
    private final BillService billService;
    private final PaymentService paymentService;

    public ParkingLotController(ParkingLot parkingLot, TokenService tokenService, BillService billService,
                                PaymentService paymentService) {
        this.parkingLot = parkingLot;
        this.tokenService = tokenService;
        this.billService = billService;
        this.paymentService = paymentService;
    }

    public Token enter(Vehicle vehicle, Gate entryGate) {
        return tokenService.issueToken(parkingLot, vehicle, entryGate);
    }

    public Bill exit(String tokenNumber, Gate exitGate) {
        return billService.generateBill(parkingLot, tokenNumber, exitGate);
    }

    public Payment pay(String billNumber, int amount, PaymentMode mode, String paidBy) {
        return paymentService.pay(billService.getBill(billNumber), amount, mode, paidBy);
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }
}
