package com.scaler.LLD.Module_3.Class_5;

import com.scaler.LLD.Module_3.Class_5.model.Floor;
import com.scaler.LLD.Module_3.Class_5.model.ParkingSpot;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.util.ArrayList;
import java.util.List;

/**
 * The bidirectional relationship, in numbers. "Which floor is this spot on?" -- without the
 * back-reference you search every floor's spots; with ParkingSpot.floor it's one step.
 */
public class FloorLookupDemo {
    public static void main(String[] args) {
        List<Floor> floors = new ArrayList<>();
        for (int f = 0; f < 10; f++) {
            Floor floor = new Floor("Floor " + f);
            for (int s = 0; s < 200; s++) {
                floor.addSpot(f + "-" + s, VehicleType.CAR);
            }
            floors.add(floor);
        }
        ParkingSpot first = floors.get(0).getSpots().get(0);
        ParkingSpot last = floors.get(9).getSpots().get(199);

        System.out.println("=== 1. Without the back-reference: search floor by floor, spot by spot ===");
        for (ParkingSpot spot : new ParkingSpot[]{first, last}) {
            int[] checked = {0};
            Floor found = findFloorBySearching(floors, spot, checked);
            System.out.printf("  spot %-6s -> %s after checking %,d spot%s%n", spot.getName(), found, checked[0],
                    checked[0] == 1 ? "" : "s");
        }

        System.out.println("\n=== 2. With the back-reference (ParkingSpot.floor): one step ===");
        for (ParkingSpot spot : new ParkingSpot[]{first, last}) {
            System.out.printf("  spot %-6s -> %s, spot.getFloor()%n", spot.getName(), spot.getFloor());
        }
        System.out.println("\n  10 floors x 200 spots: up to 2,000 checks vs 1. The price: one more field to keep");
        System.out.println("  in sync -- which is why only Floor.addSpot() creates spots and sets it.");
    }

    static Floor findFloorBySearching(List<Floor> floors, ParkingSpot target, int[] checked) {
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getSpots()) {
                checked[0]++;
                if (spot == target) {
                    return floor;
                }
            }
        }
        return null;
    }
}
