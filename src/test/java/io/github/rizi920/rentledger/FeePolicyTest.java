package io.github.rizi920.rentledger;

import io.github.rizi920.rentledger.service.FeePolicy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FeePolicyTest {

    private final FeePolicy policy = new FeePolicy(new BigDecimal("0.08"), new BigDecimal("5000"));

    @ParameterizedTest(name = "collected {0} -> fee {1}")
    @CsvSource({
            "0,       0.00",     // nothing collected, nothing charged
            "150000,  12000.00", // percentage applies
            "40000,   5000.00",  // minimum fee applies
            "3000,    3000.00",  // fee never exceeds what was collected
            "62500.55, 5000.04", // rounding to two decimals (HALF_UP)
    })
    void appliesRateMinimumAndCap(String collected, String expectedFee) {
        assertThat(policy.feeFor(new BigDecimal(collected))).isEqualByComparingTo(expectedFee);
    }
}
