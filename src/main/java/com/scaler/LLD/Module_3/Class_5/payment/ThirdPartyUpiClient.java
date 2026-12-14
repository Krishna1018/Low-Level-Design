package com.scaler.LLD.Module_3.Class_5.payment;

/**
 * Stands in for a third-party UPI provider's SDK: its own method names, amounts in paise, and
 * string response codes. We can't change this class -- that's why it gets an adapter.
 * (Simulated: it declines any single collect request above Rs 2,000.)
 */
public class ThirdPartyUpiClient {
    public static final class CollectResponse {
        private final String code;
        private final String referenceId;

        CollectResponse(String code, String referenceId) {
            this.code = code;
            this.referenceId = referenceId;
        }

        public String getCode() {
            return code;
        }

        public String getReferenceId() {
            return referenceId;
        }
    }

    private int nextReference = 1;

    public CollectResponse collectRequest(String payerVpa, long amountInPaise, String remarks) {
        String code = amountInPaise <= 2_000_00 ? "00" : "Z9";
        return new CollectResponse(code, "UPI-REF-" + nextReference++);
    }
}
