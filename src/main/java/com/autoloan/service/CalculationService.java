package com.autoloan.service;
import com.autoloan.config.AutoLoanConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
@Service
@RequiredArgsConstructor
public class CalculationService {
    private final AutoLoanConfig config;
    // ---------------------------------------------------
    // Cálculo del saldo después del compromiso de pago
    // ---------------------------------------------------
    public BigDecimal calculateSaldo(BigDecimal outstanding, BigDecimal paymentCommitment) {
        return outstanding.subtract(paymentCommitment);
    }
    // ---------------------------------------------------
    // Cálculo del Monto Seguro Total
    // insurance.amount * (tenor_months / 12)
    // ---------------------------------------------------
    public BigDecimal calculateMontoSeguro(BigDecimal insuranceAmount, int tenorMonths) {
        BigDecimal factor = BigDecimal.valueOf(tenorMonths)
                .divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        return insuranceAmount.multiply(factor);
    }
    // ---------------------------------------------------
    // Monto Ree = Saldo + Monto Seguro Total
    // ---------------------------------------------------
    public BigDecimal calculateMontoRee(BigDecimal saldo, BigDecimal montoSeguro) {
        return saldo.add(montoSeguro);
    }
    // ---------------------------------------------------
    // Mensualidad GENERAL
    // Fórmula oficial del documento:
    //
    // TASA_MENSUAL = (TASA/100) / 360 * 30.5
    // numerador = Monto_Ree * TASA_MENSUAL
    // denominador = 1 - (1 + TASA_MENSUAL)^(-PLAZO)
    // mensualidad = numerador / denominador
    // mensualidad_truncada = TRUNCAR(mensualidad, 2)
    // ---------------------------------------------------
    public BigDecimal calculateMensualidad(BigDecimal montoRee, BigDecimal tasaAnual, int tenorMonths) {
        // TASA_MENSUAL = (TASA/100)/360*30.5
        BigDecimal tasaMensual = tasaAnual
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(config.getConstants().getDaysYear()), 10, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(config.getConstants().getDaysMonth()));
        // numerador = MontoRee * tasaMensual
        BigDecimal numerador = montoRee.multiply(tasaMensual);
        // denominador = 1 - (1 + tasaMensual)^(-tenorMonths)
        BigDecimal unoMasTasa = BigDecimal.ONE.add(tasaMensual);
        BigDecimal potenciaNegativa = unoMasTasa.pow(-tenorMonths, java.math.MathContext.DECIMAL64);
        BigDecimal denominador = BigDecimal.ONE.subtract(potenciaNegativa);
        BigDecimal mensualidad = numerador.divide(denominador, 10, RoundingMode.HALF_UP);
        // truncar a 2 decimales (NO redondear)
        return trunc(mensualidad, config.getDecimalsOut());
    }
    // ---------------------------------------------------
    // Mensualidad con tasa ZERO RATE (0.01%)
    // ---------------------------------------------------
    public BigDecimal calculateMensualidadZero(BigDecimal montoRee, int tenorMonths) {
        BigDecimal tasaZero = config.getZeroRate(); // 0.01
        return calculateMensualidad(montoRee, tasaZero, tenorMonths);
    }
    // ---------------------------------------------------
    // Método para TRUNCAR (NO redondear)
    // ---------------------------------------------------
    public BigDecimal trunc(BigDecimal value, int decimals) {
        return value.setScale(decimals, RoundingMode.DOWN);
    }
}