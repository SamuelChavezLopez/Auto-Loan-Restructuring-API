package com.autoloan.validator;
import com.autoloan.config.AutoLoanConfig;
import com.autoloan.exception.BusinessException;
import com.autoloan.model.EvaluateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
public class AutoLoanValidatorTest {
    private AutoLoanValidator validator;
    @BeforeEach
    void setup() {
        AutoLoanConfig config = new AutoLoanConfig();
        AutoLoanConfig.TenorRule rule = new AutoLoanConfig.TenorRule();
        rule.setId(1);
        rule.setRemainingTermFrom(1);
        rule.setRemainingTermTo(12);
        rule.setAvailableTenors(List.of(12, 24, 36));
        rule.setInterestRate(new BigDecimal("9"));
        rule.setActive(true);
        config.setTenorMatrix(List.of(rule));
        validator = new AutoLoanValidator(config);
    }
    @Test
    void testPaymentCommitmentZeroThrowsError() {
        EvaluateRequest req = new EvaluateRequest();
        EvaluateRequest.PaymentCommitment pc = new EvaluateRequest.PaymentCommitment();
        pc.setAmount(BigDecimal.ZERO);
        req.setPayment_commitment(pc);
        EvaluateRequest.Money ob = new EvaluateRequest.Money();
        ob.setAmount(new BigDecimal("100"));
        req.setOutstanding_balance(ob);
        EvaluateRequest.Money ins = new EvaluateRequest.Money();
        ins.setAmount(new BigDecimal("10"));
        req.setInsurance(ins);
        req.setTenor_months(12);
        req.setRemaining_term(5);
        req.setIs_zero_rate("Y");
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> validator.validate(req)
        );
        assertTrue(ex.getMessage().contains("greater than 0"));
    }
    @Test
    void testTenorNotAllowed() {
        EvaluateRequest req = createValidRequest();
        req.setTenor_months(48); // no permitido
        BusinessException ex = assertThrows(
                BusinessException.class, () -> validator.validate(req)
        );
        assertTrue(ex.getMessage().contains("not permitted"));
    }
    private EvaluateRequest createValidRequest() {
        EvaluateRequest req = new EvaluateRequest();
        EvaluateRequest.Money ob = new EvaluateRequest.Money();
        ob.setAmount(new BigDecimal("20000"));
        req.setOutstanding_balance(ob);
        EvaluateRequest.Money ins = new EvaluateRequest.Money();
        ins.setAmount(new BigDecimal("0"));
        req.setInsurance(ins);
        EvaluateRequest.PaymentCommitment pc = new EvaluateRequest.PaymentCommitment();
        pc.setAmount(new BigDecimal("5000"));
        req.setPayment_commitment(pc);
        req.setTenor_months(12);
        req.setRemaining_term(6);
        req.setIs_zero_rate("N");
        return req;
    }
}