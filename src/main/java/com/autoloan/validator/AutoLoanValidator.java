package com.autoloan.validator;
import com.autoloan.config.AutoLoanConfig;
import com.autoloan.exception.BusinessException;
import com.autoloan.model.EvaluateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;
@Component
@RequiredArgsConstructor
public class AutoLoanValidator {
    private final AutoLoanConfig config;
    // ------------------------------
    // MÉTODO PRINCIPAL DE VALIDACIÓN
    // ------------------------------
    public AutoLoanConfig.TenorRule validate(EvaluateRequest req) {
        validateRequiredFields(req);
        validateRemainingTerm(req);
        validatePaymentCommitment(req);
        AutoLoanConfig.TenorRule rule = validateTenorRules(req);
        return rule;
    }
    // ------------------------------
    // VALIDAR CAMPOS OBLIGATORIOS
    // ------------------------------
    private void validateRequiredFields(EvaluateRequest req) {
        if (req.getOutstanding_balance() == null)
            throw new BusinessException("outstanding_balance is required");
        if (req.getOutstanding_balance().getAmount() == null)
            throw new BusinessException("outstanding_balance.amount is required");
        if (req.getRemaining_term() == null)
            throw new BusinessException("remaining_term is required");
        if (req.getTenor_months() == null)
            throw new BusinessException("tenor_months is required");
        if (req.getPayment_commitment() == null)
            throw new BusinessException("payment_commitment is required");
        if (req.getPayment_commitment().getAmount() == null)
            throw new BusinessException("payment_commitment.amount is required");
        if (req.getInsurance() == null)
            throw new BusinessException("insurance is required");
        if (req.getInsurance().getAmount() == null)
            throw new BusinessException("insurance.amount is required");
        if (req.getIs_zero_rate() == null)
            throw new BusinessException("is_zero_rate is required");
        if (!req.getIs_zero_rate().equals("Y") && !req.getIs_zero_rate().equals("N"))
            throw new BusinessException("is_zero_rate must be 'Y' or 'N'");
    }
    // ------------------------------
    // VALIDAR remaining_term
    // ------------------------------
    private void validateRemainingTerm(EvaluateRequest req) {
        if (req.getRemaining_term() <= 0) {
            throw new BusinessException("remaining_term must be greater than 0");
        }
    }
    // ------------------------------
    // VALIDAR payment_commitment
    // ------------------------------
    private void validatePaymentCommitment(EvaluateRequest req) {
        if (req.getPayment_commitment().getAmount().compareTo(
                java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                "payment_commitment.amount must be greater than 0 for auto loans"
            );
        }
    }
    // --------------------------------------------
    // VALIDAR MATRIZ DE PLAZOS (REGLA MÁS IMPORTANTE)
    // --------------------------------------------
    private AutoLoanConfig.TenorRule validateTenorRules(EvaluateRequest req) {
        int remaining = req.getRemaining_term();
        int requestedTenor = req.getTenor_months();
        Optional<AutoLoanConfig.TenorRule> ruleOpt =
                config.getTenorMatrix().stream()
                        .filter(r ->
                                r.isActive() &&
                                remaining >= r.getRemainingTermFrom() &&
                                remaining <= r.getRemainingTermTo()
                        ).findFirst();
        if (ruleOpt.isEmpty()) {
            throw new BusinessException(
                    "No tenor rule found for remaining_term " + remaining
            );
        }
        AutoLoanConfig.TenorRule rule = ruleOpt.get();
        if (!rule.getAvailableTenors().contains(requestedTenor)) {
            throw new BusinessException(
              "tenor_months " + requestedTenor +
              " not permitted for remaining_term " + remaining
            );
        }
        return rule;
    }
}