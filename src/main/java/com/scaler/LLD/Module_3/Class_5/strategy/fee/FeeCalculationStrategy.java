package com.scaler.LLD.Module_3.Class_5.strategy.fee;

import com.scaler.LLD.Module_3.Class_5.model.Token;

import java.time.LocalDateTime;

/** How much a stay costs, in whole rupees. Swappable while the lot runs (normal days, event days, ...). */
public interface FeeCalculationStrategy {
    int calculateFee(Token token, LocalDateTime exitTime);
}
