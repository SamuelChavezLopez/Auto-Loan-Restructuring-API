package com.autoloan.model;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class EvaluateRequest {
    private Money outstanding_balance;
    private String interest_rate;
    private Integer tenor_months;
    private Integer remaining_term;
    private String is_zero_rate;
    private PaymentCommitment payment_commitment;
    private Money insurance;
    @Data
    public static class Money {
        private BigDecimal amount;
        private String currency;
    }
    @Data
    public static class PaymentCommitment {
        private BigDecimal amount;
        private String currency;
        private String date; // formato yyyy-MM-dd
    }
}