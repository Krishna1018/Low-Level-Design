package com.scaler.LLD.Module_3.Class_5.payment;

import com.scaler.LLD.Module_3.Class_5.model.enums.PaymentStatus;

/** What our system expects from any online payment provider. Providers are plugged in through adapters. */
public interface PaymentGateway {
    PaymentStatus pay(String billNumber, int amount, String paidBy);
}
