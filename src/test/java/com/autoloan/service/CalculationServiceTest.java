package com.autoloan.service;
import com.autoloan.config.AutoLoanConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
public class CalculationServiceTest {
    private CalculationService calc;
    @BeforeEach
    void setup() {
        AutoLoanConfig config = new AutoLoanConfig();
        AutoLoanConfig.Constants constants = new AutoLoanConfig.Constants();
        constants.setDaysYear(360);
        constants.setDaysMonth(30.5);
        constants.setCien(100);
        config.setConstants(constants);
        config.setZeroRate(new BigDecimal("0.01"));
        config.setDecimalsOut(2);
        calc = new CalculationService(config);
    }
    @Test
    void testCalculoMontoSeguro() {
        BigDecimal result = calc.calculateMontoSeguro(new BigDecimal("50"), 24);
        assertEquals(new BigDecimal("100.00"), result.setScale(2));
    }
    @Test
    void testTruncamiento() {
        BigDecimal result = calc.trunc(new BigDecimal("2840.1899"), 2);
        assertEquals("2840.18", result.toPlainString());
    }
    @Test
    void testCalculoSaldo() {
        BigDecimal result = calc.calculateSaldo(new BigDecimal("42820.17"), new BigDecimal("10000"));
        assertEquals("32820.17", result.toPlainString());
    }
}