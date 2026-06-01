package com.autoloan.controller;
import com.autoloan.model.EvaluateRequest;
import com.autoloan.model.EvaluateResponse;
import com.autoloan.service.AutoLoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/v1/product/credit-facility/auto-loan/restructuring")
@RequiredArgsConstructor
public class AutoLoanController {
    private final AutoLoanService service;
    // ----------------------------------------------------
    // POST /evaluate
    // ----------------------------------------------------
    @PostMapping(
        value = "/evaluate",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public EvaluateResponse evaluate(
            // --------- HEADERS CORPORATIVOS OBLIGATORIOS ---------
            @RequestHeader("x-b3-traceid") String traceId,
            @RequestHeader("x-b3-spanid") String spanId,
            @RequestHeader("x-channel-id") String channelId,
            @RequestHeader("sub-channel-id") String subChannelId,
            @RequestHeader("x-originating-appl-code") String appCode,
            @RequestHeader("x-country-code") String countryCode,
            @RequestHeader("x-api-version") String apiVersion,
            @RequestHeader("x-user-context") String userContext,
            // --------- BODY DEL REQUEST --------------------------
            @RequestBody EvaluateRequest request
    ) {
        // Aquí podrías loggear los headers si lo deseas
        // (no indispensable para esta implementación)
        return service.evaluate(request);
    }
}