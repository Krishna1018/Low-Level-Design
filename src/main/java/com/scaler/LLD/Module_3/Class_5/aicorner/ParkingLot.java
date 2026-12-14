package com.scaler.LLD.Module_3.Class_5.aicorner;

/**
 * The class from the AI code-review activity, exactly as given (only this comment and the package line
 * are added). Don't fix it: CodeReviewDemo runs it to show what's wrong. The design from class is in
 * the model, strategy, payment and service packages.
 */
class ParkingLot {
    int totalSpots;
    boolean[] spotOccupied;
    String[] vehicleNumbers;
    boolean isFull;


    void parkVehicle(String vehicleNumber, String vehicleType) {
        for (int i = 0; i < totalSpots; i++) {
            if (!spotOccupied[i]) {
                spotOccupied[i] = true;
                vehicleNumbers[i] = vehicleNumber;
                System.out.println("Parked at spot " + i);
                return;
            }
        }
        isFull = true;
        System.out.println("Parking full");
    }


    double calculateFee(String vehicleType, int hours) {
        if (vehicleType.equals("CAR")) {
            return hours * 20;
        } else if (vehicleType.equals("BIKE")) {
            return hours * 10;
        } else if (vehicleType.equals("TRUCK")) {
            return hours * 50;
        }
        return 0;
    }


    void makePayment(String mode, double amount) {
        if (mode.equals("CASH")) {
            System.out.println("Cash received: " + amount);
        } else if (mode.equals("ONLINE")) {
            System.out.println("Redirecting to payment gateway...");
        }
    }
}
