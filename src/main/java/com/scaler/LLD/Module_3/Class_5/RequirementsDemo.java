package com.scaler.LLD.Module_3.Class_5;

import com.scaler.LLD.Module_3.Class_5.model.Bill;
import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.Vehicle;
import com.scaler.LLD.Module_3.Class_5.model.enums.FloorStatus;
import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;
import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentMode;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;
import com.scaler.LLD.Module_3.Class_5.service.TokenService;
import com.scaler.LLD.Module_3.Class_5.strategy.fee.HourlyRateStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.NearestSpotStrategy;

import java.time.Duration;
import java.util.Map;

/** Every requirement from class, and what happens when someone breaks it. */
public class RequirementsDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. Quiz 1: both TRUCK spots full, CAR spots free -- a third truck arrives ===");
        SampleLot s = new SampleLot();
        s.controller.enter(new Vehicle("TRUCK-1", "Fresh Foods", VehicleType.TRUCK), s.e1);
        s.controller.enter(new Vehicle("TRUCK-2", "Fresh Foods", VehicleType.TRUCK), s.e1);
        System.out.println("  free CAR spots: " + s.lot.countAvailable(VehicleType.CAR) + ", free TRUCK spots: "
                + s.lot.countAvailable(VehicleType.TRUCK));
        attempt(() -> s.controller.enter(new Vehicle("TRUCK-3", "Fresh Foods", VehicleType.TRUCK), s.e1));

        System.out.println("\n=== 2. Gates: entry only through ENTRY gates, exit only through EXIT gates ===");
        SampleLot g = new SampleLot();
        attempt(() -> g.controller.enter(new Vehicle("KA-01-1111", "Asha", VehicleType.CAR), g.x1));
        Token token = g.controller.enter(new Vehicle("KA-01-1111", "Asha", VehicleType.CAR), g.e1);
        attempt(() -> g.controller.exit(token.getTokenNumber(), g.e2));

        System.out.println("\n=== 3. The same car can't enter twice; a token works only once ===");
        attempt(() -> g.controller.enter(new Vehicle("KA-01-1111", "Asha", VehicleType.CAR), g.e2));
        g.controller.exit(token.getTokenNumber(), g.x1);
        attempt(() -> g.controller.exit(token.getTokenNumber(), g.x1));
        attempt(() -> g.controller.exit("T-999", g.x1));

        System.out.println("\n=== 4. A closed floor is skipped ===");
        SampleLot c = new SampleLot();
        c.ground.setStatus(FloorStatus.CLOSED);
        System.out.println("  Ground is CLOSED -> " + c.controller.enter(new Vehicle("KA-04-4444", "Ira", VehicleType.CAR), c.e1));

        System.out.println("\n=== 5. A vehicle type the lot doesn't accept ===");
        Floor only = new Floor("Ground");
        only.addSpot("C1", VehicleType.CAR);
        Gate in = new Gate("IN", GateType.ENTRY, c.ravi);
        Gate out = new Gate("OUT", GateType.EXIT, c.meena);
        ParkingLot carsOnly = ParkingLot.getBuilder().setName("Mall Parking").addFloor(only).addGate(in).addGate(out)
                .allow(VehicleType.CAR).setSlotAssignmentStrategy(new NearestSpotStrategy())
                .setFeeCalculationStrategy(new HourlyRateStrategy(Map.of(VehicleType.CAR, 30))).build();
        TokenService mallTokens = new TokenService(c.clock);
        attempt(() -> mallTokens.issueToken(carsOnly, new Vehicle("TRUCK-9", "Movers", VehicleType.TRUCK), in));

        System.out.println("\n=== 6. A lot that couldn't work is refused when it's built ===");
        attempt(() -> ParkingLot.getBuilder().setName("No Exit").addFloor(new Floor("G")).addGate(in)
                .allow(VehicleType.CAR).setSlotAssignmentStrategy(new NearestSpotStrategy())
                .setFeeCalculationStrategy(new HourlyRateStrategy(Map.of(VehicleType.CAR, 30))).build());

        System.out.println("\n=== 7. Fees count every started hour ===");
        for (int minutes : new int[]{10, 60, 120, 121}) {
            SampleLot f = new SampleLot();
            Token t = f.controller.enter(new Vehicle("KA-05-5555", "Neel", VehicleType.CAR), f.e1);
            f.clock.advance(Duration.ofMinutes(minutes));
            System.out.printf("  %3d minutes -> Rs %d%n", minutes, f.controller.exit(t.getTokenNumber(), f.x1).getAmount());
        }

        System.out.println("\n=== 8. Payments: no overpaying; a declined UPI payment changes nothing ===");
        SampleLot p = new SampleLot();
        Token t = p.controller.enter(new Vehicle("TRUCK-7", "Movers", VehicleType.TRUCK), p.e1);
        p.clock.advance(Duration.ofHours(50));
        Bill bill = p.controller.exit(t.getTokenNumber(), p.x1);
        System.out.println("  " + bill + "  (50 hours x Rs 50)");
        attempt(() -> p.controller.pay(bill.getBillNumber(), 5000, PaymentMode.CASH, "Movers"));
        System.out.println("  " + p.controller.pay(bill.getBillNumber(), 2500, PaymentMode.UPI, "movers@upi")
                + "  (the provider declines over Rs 2,000)");
        System.out.println("  " + p.controller.pay(bill.getBillNumber(), 1500, PaymentMode.UPI, "movers@upi"));
        System.out.println("  " + p.controller.pay(bill.getBillNumber(), 1000, PaymentMode.CASH, "Movers"));
        System.out.println("  " + bill + " -> paid: " + bill.isPaid() + ", attempts: " + bill.getPayments().size());
    }

    private static void attempt(java.util.function.Supplier<?> action) {
        try {
            System.out.println("  accepted: " + action.get());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  refused: " + e.getMessage());
        }
    }
}
