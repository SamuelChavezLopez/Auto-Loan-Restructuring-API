package com.autoloan.model;
import lombok.Data;
@Data
public class EvaluateResponse {
    private String status;
    private String code;
    private String message;
    private DataResponse data;
    @Data
    public static class DataResponse {
        private EvaluateWO evaluate_wo_pay_comm;
        private EvaluateW evaluate_w_pay_comm;
    }
    @Data
    public static class EvaluateWO {
        private Money outstanding_balance;
        private Money monthly_installment;
        private String tenor_months;
    }
    @Data
    public static class EvaluateW {
        private PaymentCommitment payment_commitment;
        private Money monthly_installment;
        private Money outstanding_balance;
        private String tenor_months;
        private RateZero rate_zero; // solo cuando aplica
    }
    @Data
    public static class RateZero {
        private String pay_term_1_to_6;
        private String currency;
    }
    @Data
    public static class Money {
        private String amount;
        private String currency;
    }
    @Data
    public static class PaymentCommitment {
        private String amount;
        private String currency;
    }
}