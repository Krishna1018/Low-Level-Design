package com.scaler.LLD.Module_3.Class_5.model;

import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generated at the exit gate from the token. Money is a whole number (rupees), never a double.
 * A bill can be settled by several payments (partial payments); whether it's paid is computed
 * from the successful ones rather than stored, so it can't go out of date.
 */
public class Bill {
    private final String billNumber;
    private final Token token;
    private final LocalDateTime exitTime;
    private final int amount;
    private final Gate exitGate;
    private final List<Payment> payments = new ArrayList<>();

    public Bill(String billNumber, Token token, LocalDateTime exitTime, int amount, Gate exitGate) {
        this.billNumber = billNumber;
        this.token = token;
        this.exitTime = exitTime;
        this.amount = amount;
        this.exitGate = exitGate;
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public int getAmountPaid() {
        return payments.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCESS).mapToInt(Payment::getAmount).sum();
    }

    public int getAmountDue() {
        return amount - getAmountPaid();
    }

    public boolean isPaid() {
        return getAmountDue() == 0;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public Token getToken() {
        return token;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public int getAmount() {
        return amount;
    }

    public Gate getExitGate() {
        return exitGate;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    @Override
    public String toString() {
        boolean sameDay = token.getEntryTime().toLocalDate().equals(exitTime.toLocalDate());
        return billNumber + ": token " + token.getTokenNumber() + ", " + (sameDay ? token.getEntryTime().toLocalTime() : token.getEntryTime())
                + " -> " + (sameDay ? exitTime.toLocalTime() : exitTime) + " at " + exitGate.getName() + ", amount Rs " + amount
                + ", paid Rs " + getAmountPaid() + ", due Rs " + getAmountDue();
    }
}
