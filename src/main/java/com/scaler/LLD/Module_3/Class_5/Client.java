package com.scaler.LLD.Module_3.Class_5;

import com.scaler.LLD.Module_3.Class_5.controller.ParkingLotController;
import com.scaler.LLD.Module_3.Class_5.model.Bill;
import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.Vehicle;
import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentMode;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;
import com.scaler.LLD.Module_3.Class_5.strategy.fee.FlatRateStrategy;

import java.time.Duration;
import java.util.Map;

/**
 * The agreed interaction mode: a hard-coded main(). One day at the lot: vehicles enter through two
 * entry gates and get tokens, a car leaves and gets a bill, pays it in two parts (cash, then UPI
 * through the third-party gateway), and the fee strategy is swapped for an event in the evening.
 */
public class Client {
    public static void main(String[] args) {
        SampleLot s = new SampleLot();
        ParkingLotController controller = s.controller;

        System.out.println("=== 1. The lot ===");
        printLot(s);

        System.out.println("\n=== 2. Entry: a token with the spot already assigned ===");
        Token car = controller.enter(new Vehicle("KA-01-1111", "Asha", VehicleType.CAR), s.e1);
        System.out.println("  " + car);
        s.clock.advance(Duration.ofMinutes(15));
        Token bike = controller.enter(new Vehicle("KA-02-2222", "Vikram", VehicleType.BIKE), s.e2);
        System.out.println("  " + bike);
        s.clock.advance(Duration.ofMinutes(15));
        Token truck = controller.enter(new Vehicle("KA-03-3333", "Fresh Foods", VehicleType.TRUCK), s.e1);
        System.out.println("  " + truck);

        System.out.println("\n=== 3. Exit at 12:40: return the token, get a bill ===");
        s.clock.advance(Duration.ofMinutes(130));
        Bill bill = controller.exit(car.getTokenNumber(), s.x1);
        System.out.println("  " + bill);
        System.out.println("  2h 40m = 3 started hours x Rs 20; spot " + car.getAssignedSlot().getName()
                + " is " + car.getAssignedSlot().getStatus() + " again");

        System.out.println("\n=== 4. Partial payments: Rs 20 cash, then the rest by UPI ===");
        System.out.println("  " + controller.pay(bill.getBillNumber(), 20, PaymentMode.CASH, "Asha"));
        System.out.println("  " + controller.pay(bill.getBillNumber(), bill.getAmountDue(), PaymentMode.UPI, "asha@upi"));
        System.out.println("  " + bill + " -> paid: " + bill.isPaid());

        System.out.println("\n=== 5. Evening event: switch to a flat fee without touching anything else ===");
        s.lot.setFeeCalculationStrategy(new FlatRateStrategy(Map.of(VehicleType.BIKE, 50, VehicleType.CAR, 100,
                VehicleType.TRUCK, 300)));
        s.clock.advance(Duration.ofHours(5));
        Bill bikeBill = controller.exit(bike.getTokenNumber(), s.x1);
        System.out.println("  " + bikeBill + "  (flat Rs 50, however long)");
        System.out.println("  " + controller.pay(bikeBill.getBillNumber(), 50, PaymentMode.CASH, "Vikram"));
    }

    static void printLot(SampleLot s) {
        System.out.println("  " + s.lot.getName() + ", gates " + s.lot.getGates() + ", accepts " + s.lot.getAllowedVehicles());
        for (Floor floor : s.lot.getFloors()) {
            StringBuilder line = new StringBuilder("  " + floor.getFloorName() + ":");
            for (ParkingSpot spot : floor.getSpots()) {
                line.append(" ").append(spot.getName()).append("-").append(spot.getVehicleType());
            }
            System.out.println(line);
        }
    }
}
