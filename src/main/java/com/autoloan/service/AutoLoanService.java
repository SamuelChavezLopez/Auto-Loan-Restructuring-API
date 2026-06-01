package com.autoloan.service;
import com.autoloan.config.AutoLoanConfig;
import com.autoloan.exception.BusinessException;
import com.autoloan.model.EvaluateRequest;
import com.autoloan.model.EvaluateResponse;
import com.autoloan.validator.AutoLoanValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
@Service
@RequiredArgsConstructor
public class AutoLoanService {
    private final AutoLoanValidator validator;
    private final CalculationService calc;
    private final AutoLoanConfig config;
    // -----------------------------------------------------
    // MÉTODO PRINCIPAL DEL SERVICIO
    // -----------------------------------------------------
    public EvaluateResponse evaluate(EvaluateRequest req) {
        // 1. VALIDACIONES (regla de negocio, matriz, campos)
        AutoLoanConfig.TenorRule rule = validator.validate(req);
        // 2. CÁLCULO DEL SALDO
        BigDecimal saldo = calc.calculateSaldo(
                req.getOutstanding_balance().getAmount(),
                req.getPayment_commitment().getAmount()
        );
        // 3. CÁLCULO MONTO SEGURO TOTAL
        BigDecimal montoSeguro = calc.calculateMontoSeguro(
                req.getInsurance().getAmount(),
                req.getTenor_months()
        );
        // 4. CÁLCULO MONTO A REESTRUCTURAR
        BigDecimal montoRee = calc.calculateMontoRee(saldo, montoSeguro);
        // 5. MENSUALIDAD NORMAL (tasa del YAML o matriz)
        BigDecimal mensualidad = calc.calculateMensualidad(
                montoRee,
                rule.getInterestRate(),      // tasa por regla de negocio
                req.getTenor_months()
        );
        // -----------------------------------------------------
        // 6. CONSTRUIR RESPUESTA
        // -----------------------------------------------------
        EvaluateResponse response = new EvaluateResponse();
        response.setStatus("OK");
        response.setCode("200");
        response.setMessage("Records retrieved successfully");
        EvaluateResponse.DataResponse data = new EvaluateResponse.DataResponse();
        response.setData(data);
        // -----------------------------------------------------
        // BLOQUE evaluate_wo_pay_comm (VALORES EN 0)
        // -----------------------------------------------------
        EvaluateResponse.EvaluateWO wo = new EvaluateResponse.EvaluateWO();
        data.setEvaluate_wo_pay_comm(wo);
        EvaluateResponse.Money woOut = new EvaluateResponse.Money();
        woOut.setAmount("0.00");
        woOut.setCurrency(req.getPayment_commitment().getCurrency());
        wo.setOutstanding_balance(woOut);
        EvaluateResponse.Money woMon = new EvaluateResponse.Money();
        woMon.setAmount("0.00");
        woMon.setCurrency(req.getPayment_commitment().getCurrency());
        wo.setMonthly_installment(woMon);
        wo.setTenor_months("0");
        // -----------------------------------------------------
        // BLOQUE evaluate_w_pay_comm (REAL)
        // -----------------------------------------------------
        EvaluateResponse.EvaluateW w = new EvaluateResponse.EvaluateW();
        data.setEvaluate_w_pay_comm(w);
        // payment_commitment
        EvaluateResponse.PaymentCommitment pc = new EvaluateResponse.PaymentCommitment();
        pc.setAmount(req.getPayment_commitment().getAmount().toPlainString());
        pc.setCurrency(req.getPayment_commitment().getCurrency());
        w.setPayment_commitment(pc);
        // outstanding_balance
        EvaluateResponse.Money wOut = new EvaluateResponse.Money();
        wOut.setAmount(saldo.toPlainString());
        wOut.setCurrency(req.getPayment_commitment().getCurrency());
        w.setOutstanding_balance(wOut);
        // monthly_installment
        EvaluateResponse.Money wMon = new EvaluateResponse.Money();
        wMon.setAmount(mensualidad.toPlainString());
        wMon.setCurrency(req.getPayment_commitment().getCurrency());
        w.setMonthly_installment(wMon);
        w.setTenor_months(req.getTenor_months().toString());
        // -----------------------------------------------------
        // 7. CÁLCULO TASA CERO (SI is_zero_rate = Y)
        // -----------------------------------------------------
        if (req.getIs_zero_rate().equals("Y")) {
            BigDecimal mensualidadZero = calc.calculateMensualidadZero(
                    montoRee,
                    req.getTenor_months()
            );
            EvaluateResponse.RateZero rz = new EvaluateResponse.RateZero();
            rz.setPay_term_1_to_6(mensualidadZero.toPlainString());
            rz.setCurrency(req.getPayment_commitment().getCurrency());
            w.setRate_zero(rz);
        }
        return response;
    }
}