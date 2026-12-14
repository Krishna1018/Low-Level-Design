package com.scaler.LLD.Module_3.Class_5.service;

import com.scaler.LLD.Module_3.Class_5.model.Bill;
import com.scaler.LLD.Module_3.Class_5.model.Payment;
import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentMode;
import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentStatus;
import com.scaler.LLD.Module_3.Class_5.payment.PaymentGateway;

/**
 * Settles bills, possibly in several parts. CASH succeeds at the gate; UPI goes through the
 * PaymentGateway (an adapter over the third-party provider). Every attempt is recorded on the bill.
 */
public class PaymentService {
    private final PaymentGateway onlineGateway;
    private int nextPayment = 1;

    public PaymentService(PaymentGateway onlineGateway) {
        this.onlineGateway = onlineGateway;
    }

    public Payment pay(Bill bill, int amount, PaymentMode mode, String paidBy) {
        if (amount <= 0) {
            throw new IllegalArgumentException("a payment must be more than Rs 0");
        }
        if (amount > bill.getAmountDue()) {
            throw new IllegalArgumentException("Rs " + amount + " is more than the Rs " + bill.getAmountDue()
                    + " due on " + bill.getBillNumber());
        }
        PaymentStatus status = switch (mode) {
            case CASH -> PaymentStatus.SUCCESS;
            case UPI -> onlineGateway.pay(bill.getBillNumber(), amount, paidBy);
        };
        Payment payment = new Payment(String.format("P-%03d", nextPayment++), status, amount, mode, paidBy);
        bill.addPayment(payment);
        return payment;
    }
}
