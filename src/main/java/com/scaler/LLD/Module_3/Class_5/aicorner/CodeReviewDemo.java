package com.scaler.LLD.Module_3.Class_5.aicorner;

/**
 * Runs the reviewed ParkingLot class to show its problems -- including some that are easy to miss
 * when you only read it: a fresh lot reports "Parking full" for the very first car, isFull is wrong
 * while the lot is actually full, unknown or lowercase vehicle types park for free, and a "UPI"
 * payment silently does nothing.
 */
public class CodeReviewDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. A new ParkingLot, first car ever ===");
        ParkingLot fresh = new ParkingLot();
        fresh.parkVehicle("KA-01-1234", "CAR");
        System.out.println("  isFull = " + fresh.isFull + "  <- nothing ever sets totalSpots or creates the arrays");

        System.out.println("\n=== 2. totalSpots set, arrays forgotten ===");
        ParkingLot half = new ParkingLot();
        half.totalSpots = 2;
        try {
            half.parkVehicle("KA-01-1234", "CAR");
        } catch (NullPointerException e) {
            System.out.println("  NullPointerException -- spotOccupied was never created");
        }

        System.out.println("\n=== 3. Set up by hand with 2 spots: a TRUCK, then a BIKE ===");
        ParkingLot lot = new ParkingLot();
        lot.totalSpots = 2;
        lot.spotOccupied = new boolean[2];
        lot.vehicleNumbers = new String[2];
        lot.parkVehicle("TRUCK-1", "TRUCK");
        lot.parkVehicle("BIKE-1", "BIKE");
        System.out.println("  the truck took spot 0 -- spots have no type, so vehicleType is never checked");
        System.out.println("  both spots taken, isFull = " + lot.isFull + "  <- only set when someone is turned away");
        lot.parkVehicle("CAR-1", "CAR");
        System.out.println("  isFull = " + lot.isFull + ", and there's no method to free a spot -- it can never go back");

        System.out.println("\n=== 4. Fees for 3 hours ===");
        for (String type : new String[]{"CAR", "car", "SUV"}) {
            System.out.printf("  %-4s -> %.1f%n", type, lot.calculateFee(type, 3));
        }
        System.out.println("  unknown or lowercase types park for free; money as double; hours as an int");

        System.out.println("\n=== 5. makePayment(\"UPI\", 60) ===");
        lot.makePayment("UPI", 60);
        System.out.println("  (nothing printed, no error: only \"CASH\" and \"ONLINE\" are recognised)");
    }
}
