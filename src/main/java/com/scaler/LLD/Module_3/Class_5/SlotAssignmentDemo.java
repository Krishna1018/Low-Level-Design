package com.scaler.LLD.Module_3.Class_5;

import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.Gate;
import com.scaler.LLD.Module_3.Class_5.model.ParkingLot;
import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.User;
import com.scaler.LLD.Module_3.Class_5.model.Vehicle;
import com.scaler.LLD.Module_3.Class_5.model.enums.GateType;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;
import com.scaler.LLD.Module_3.Class_5.service.TokenService;
import com.scaler.LLD.Module_3.Class_5.strategy.fee.HourlyRateStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.LeastOccupiedFloorStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.NearestSpotStrategy;
import com.scaler.LLD.Module_3.Class_5.strategy.slot.SlotAssignmentStrategy;
import com.scaler.LLD.Module_3.Class_5.util.SimulatedClock;

import java.util.Map;

/**
 * Slot assignment as a Strategy: the same 6 cars arriving at the same 3-floor lot end up in different
 * places depending on the algorithm. Nearest-first piles everyone onto the ground floor; on a busy day,
 * least-occupied-floor spreads them out. The strategy can be swapped while the lot is running.
 */
public class SlotAssignmentDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. Normal day: NearestSpotStrategy ===");
        run(new NearestSpotStrategy(), null);

        System.out.println("\n=== 2. Busy day: LeastOccupiedFloorStrategy ===");
        run(new LeastOccupiedFloorStrategy(), null);

        System.out.println("\n=== 3. Switched at runtime: nearest for the first 3 cars, then busy-day mode ===");
        run(new NearestSpotStrategy(), new LeastOccupiedFloorStrategy());
    }

    private static void run(SlotAssignmentStrategy strategy, SlotAssignmentStrategy switchTo) {
        User op = new User("Ravi", SampleLot.at(8, 0), SampleLot.at(16, 0));
        Gate in = new Gate("E1", GateType.ENTRY, op);
        Gate out = new Gate("X1", GateType.EXIT, op);
        ParkingLot.Builder builder = ParkingLot.getBuilder().setName("Stadium Parking").addGate(in).addGate(out)
                .allow(VehicleType.CAR).setSlotAssignmentStrategy(strategy)
                .setFeeCalculationStrategy(new HourlyRateStrategy(Map.of(VehicleType.CAR, 20)));
        Floor[] floors = {new Floor("Ground"), new Floor("First"), new Floor("Second")};
        for (Floor floor : floors) {
            for (int i = 1; i <= 4; i++) {
                floor.addSpot(floor.getFloorName().charAt(0) + "" + i, VehicleType.CAR);
            }
            builder.addFloor(floor);
        }
        ParkingLot lot = builder.build();
        TokenService tokens = new TokenService(new SimulatedClock(SampleLot.at(9, 0)));
        StringBuilder spots = new StringBuilder("  spots:");
        for (int car = 1; car <= 6; car++) {
            if (car == 4 && switchTo != null) {
                lot.setSlotAssignmentStrategy(switchTo);
                spots.append("  | switched |");
            }
            Token t = tokens.issueToken(lot, new Vehicle("CAR-" + car, "Driver " + car, VehicleType.CAR), in);
            spots.append(" ").append(t.getAssignedSlot().getName());
        }
        System.out.println(spots);
        StringBuilder perFloor = new StringBuilder("  cars per floor:");
        for (Floor floor : floors) {
            perFloor.append(" ").append(floor.getFloorName()).append("=").append(4 - floor.countAvailable(VehicleType.CAR));
        }
        System.out.println(perFloor);
    }
}
