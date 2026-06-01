package com.autoloan.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import java.math.BigDecimal;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "auto-loan")
@PropertySource(value = "classpath:auto-loan-rules.yml", factory = YamlPropertySourceFactory.class)
@Data
public class AutoLoanConfig {
private BigDecimal interestRateDefault;
private BigDecimal zeroRate;
private Integer decimalsOut;
private String roundingMethod;
private Constants constants;
private Rules rules;
private List<TenorRule> tenorMatrix;
@Data
public static class Constants {
private Integer daysYear;
private Double daysMonth;
private Integer cien;
}
@Data
public static class Rules {
private boolean paymentCommitmentRequired;
}
@Data
public static class TenorRule {
private Integer id;
private Integer remainingTermFrom;
private Integer remainingTermTo;
private List<Integer> availableTenors;
private BigDecimal interestRate;
private String currency;
private boolean active;
}
}