package com.scaler.LLD.Module_3.Class_5;

import com.scaler.LLD.Module_3.Class_5.controller.ParkingLotController;
import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.User;
import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;
import com.scaler.LLD.Module_3.Class_5.payment.ThirdPartyUpiClient;
import com.scaler.LLD.Module_3.Class_5.payment.UpiPaymentGatewayAdapter;
import com.scaler.LLD.Module_3.Class_5.service.BillService;
import com.scaler.LLD.Module_3.Class_5.service.PaymentService;
import com.scaler.LLD.Module_3.Class_5.service.TokenService;
import com.scaler.LLD.Module_3.Class_5.strategy.fee.HourlyRateStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.NearestSpotStrategy;
import com.scaler.LLD.Module_3.Class_5.util.SimulatedClock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

/**
 * The lot the demos use:
 *   Ground: B1 B2 (BIKE), C1 C2 C3 (CAR), T1 (TRUCK)
 *   First:  C4 C5 C6 (CAR), T2 (TRUCK)
 *   Gates:  E1, E2 (ENTRY), X1 (EXIT)
 *   Nearest spot first; hourly rates BIKE 10, CAR 20, TRUCK 50 per started hour.
 */
public final class SampleLot {
    public static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    public final SimulatedClock clock = new SimulatedClock(at(10, 0));
    public final User ravi = new User("Ravi", at(8, 0), at(16, 0));
    public final User meena = new User("Meena", at(8, 0), at(16, 0));
    public final User arjun = new User("Arjun", at(8, 0), at(16, 0));
    public final Gate e1 = new Gate("E1", GateType.ENTRY, ravi);
    public final Gate e2 = new Gate("E2", GateType.ENTRY, arjun);
    public final Gate x1 = new Gate("X1", GateType.EXIT, meena);
    public final Floor ground = new Floor("Ground");
    public final Floor first = new Floor("First");
    public final ParkingLot lot;
    public final ParkingLotController controller;

    public SampleLot() {
        ground.addSpot("B1", VehicleType.BIKE);
        ground.addSpot("B2", VehicleType.BIKE);
        ground.addSpot("C1", VehicleType.CAR);
        ground.addSpot("C2", VehicleType.CAR);
        ground.addSpot("C3", VehicleType.CAR);
        ground.addSpot("T1", VehicleType.TRUCK);
        first.addSpot("C4", VehicleType.CAR);
        first.addSpot("C5", VehicleType.CAR);
        first.addSpot("C6", VehicleType.CAR);
        first.addSpot("T2", VehicleType.TRUCK);

        lot = ParkingLot.getBuilder()
                .setName("City Centre Parking")
                .addFloor(ground).addFloor(first)
                .addGate(e1).addGate(e2).addGate(x1)
                .allow(VehicleType.BIKE, VehicleType.CAR, VehicleType.TRUCK)
                .setSlotAssignmentStrategy(new NearestSpotStrategy())
                .setFeeCalculationStrategy(new HourlyRateStrategy(
                        Map.of(VehicleType.BIKE, 10, VehicleType.CAR, 20, VehicleType.TRUCK, 50)))
                .build();

        TokenService tokenService = new TokenService(clock);
        BillService billService = new BillService(clock, tokenService);
        PaymentService paymentService = new PaymentService(new UpiPaymentGatewayAdapter(new ThirdPartyUpiClient()));
        controller = new ParkingLotController(lot, tokenService, billService, paymentService);
    }

    public static LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(DAY, LocalTime.of(hour, minute));
    }
}
