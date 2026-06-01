package com.autoloan.service;
import com.autoloan.config.AutoLoanConfig;
import com.autoloan.model.EvaluateRequest;
import com.autoloan.model.EvaluateResponse;
import com.autoloan.validator.AutoLoanValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
public class AutoLoanServiceTest {
    private AutoLoanService service;
    @BeforeEach
    void setup() {
        AutoLoanConfig config = new AutoLoanConfig();
        AutoLoanConfig.TenorRule rule = new AutoLoanConfig.TenorRule();
        rule.setId(1);
        rule.setRemainingTermFrom(1);
        rule.setRemainingTermTo(12);
        rule.setAvailableTenors(List.of(12, 24, 36, 48));
        rule.setInterestRate(new BigDecimal("9"));
        rule.setCurrency("mxn");
        rule.setActive(true);
        config.setTenorMatrix(List.of(rule));
        AutoLoanConfig.Constants constants = new AutoLoanConfig.Constants();
        constants.setDaysYear(360);
        constants.setDaysMonth(30.5);
        config.setConstants(constants);
        config.setDecimalsOut(2);
        config.setZeroRate(new BigDecimal("0.01"));
        AutoLoanValidator validator = new AutoLoanValidator(config);
        CalculationService calc = new CalculationService(config);
        service = new AutoLoanService(validator, calc, config);
    }
    @Test
    void testEvaluateSuccess() {
        EvaluateRequest req = buildRequest();
        EvaluateResponse resp = service.evaluate(req);
        assertEquals("OK", resp.getStatus());
        assertEquals("200", resp.getCode());
        assertNotNull(resp.getData().getEvaluate_w_pay_comm());
    }
    private EvaluateRequest buildRequest() {
        EvaluateRequest req = new EvaluateRequest();
        EvaluateRequest.Money ob = new EvaluateRequest.Money();
        ob.setAmount(new BigDecimal("50000"));
        req.setOutstanding_balance(ob);
        EvaluateRequest.Money ins = new EvaluateRequest.Money();
        ins.setAmount(new BigDecimal("0"));
        req.setInsurance(ins);
        EvaluateRequest.PaymentCommitment pc = new EvaluateRequest.PaymentCommitment();
        pc.setAmount(new BigDecimal("10000"));
        req.setPayment_commitment(pc);
        req.setTenor_months(12);
        req.setRemaining_term(6);
        req.setIs_zero_rate("Y");
        req.setInterest_rate("9.00");
        return req;
    }
}