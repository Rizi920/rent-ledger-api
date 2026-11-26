package io.github.rizi920.rentledger.service;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Management fee charged on rent collected for an owner in one month:
 * {@code rate × collected}, but at least {@code minimum}, and never more than what was collected.
 * Nothing collected means no fee.
 */
@Validated
@ConfigurationProperties(prefix = "ledger.fee")
public record FeePolicy(
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal rate,
        @NotNull @DecimalMin("0.0") BigDecimal minimum) {

    public BigDecimal feeFor(BigDecimal collected) {
        if (collected.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal fee = collected.multiply(rate).max(minimum).min(collected);
        return fee.setScale(2, RoundingMode.HALF_UP);
    }
}
