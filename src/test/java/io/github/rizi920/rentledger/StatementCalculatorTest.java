package io.github.rizi920.rentledger;

import io.github.rizi920.rentledger.domain.Lease;
import io.github.rizi920.rentledger.domain.Owner;
import io.github.rizi920.rentledger.domain.Payment;
import io.github.rizi920.rentledger.domain.Property;
import io.github.rizi920.rentledger.service.FeePolicy;
import io.github.rizi920.rentledger.service.OwnerStatement;
import io.github.rizi920.rentledger.service.StatementCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StatementCalculatorTest {

    private final StatementCalculator calculator =
            new StatementCalculator(new FeePolicy(new BigDecimal("0.08"), new BigDecimal("5000")));
    private final YearMonth november = YearMonth.of(2026, 11);
    private final Owner owner = withId(new Owner("A. Khan"), 1L);
    private final Property house = withId(new Property(owner, "House 12, Street 4", "Islamabad"), 10L);
    private final Property flat = withId(new Property(owner, "Flat 3B", "Lahore"), 11L);

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    private Lease lease(long id, Property property, String rent, String start, String end) {
        return withId(new Lease(property, "Tenant " + id, new BigDecimal(rent), LocalDate.parse(start),
                end == null ? null : LocalDate.parse(end)), id);
    }

    private Payment payment(Lease lease, YearMonth period, String amount) {
        return new Payment(lease, period, new BigDecimal(amount), period.atDay(5));
    }

    @Test
    void summarisesCollectedOutstandingFeeAndPayout() {
        Lease houseLease = lease(100, house, "120000", "2026-01-01", null);
        Lease flatLease = lease(101, flat, "60000", "2026-06-01", "2027-05-31");
        List<Payment> payments = List.of(
                payment(houseLease, november, "120000"),
                payment(flatLease, november, "20000"),
                payment(flatLease, november, "10000"));

        OwnerStatement s = calculator.calculate(owner, november, List.of(houseLease, flatLease), payments);

        assertThat(s.lines()).hasSize(2);
        assertThat(s.totalDue()).isEqualByComparingTo("180000");
        assertThat(s.totalCollected()).isEqualByComparingTo("150000");
        assertThat(s.totalOutstanding()).isEqualByComparingTo("30000");
        assertThat(s.managementFee()).isEqualByComparingTo("12000");
        assertThat(s.netPayout()).isEqualByComparingTo("138000");
        assertThat(s.lines().get(1).outstanding()).isEqualByComparingTo("30000");
    }

    @Test
    void ignoresLeasesNotActiveInTheMonthAndPaymentsForOtherMonths() {
        Lease ended = lease(100, house, "50000", "2025-01-01", "2026-10-31");
        Lease current = lease(101, flat, "40000", "2026-11-01", null);
        List<Payment> payments = List.of(
                payment(current, november.minusMonths(1), "40000"),
                payment(current, november, "40000"));

        OwnerStatement s = calculator.calculate(owner, november, List.of(ended, current), payments);

        assertThat(s.lines()).extracting(OwnerStatement.Line::leaseId).containsExactly(101L);
        assertThat(s.totalCollected()).isEqualByComparingTo("40000");
        assertThat(s.managementFee()).isEqualByComparingTo("5000"); // 8% would be 3,200, so the minimum applies
        assertThat(s.netPayout()).isEqualByComparingTo("35000");
    }

    @Test
    void ownerWithNothingCollectedPaysNoFee() {
        Lease unpaid = lease(100, house, "80000", "2026-01-01", null);

        OwnerStatement s = calculator.calculate(owner, november, List.of(unpaid), List.of());

        assertThat(s.managementFee()).isEqualByComparingTo("0");
        assertThat(s.totalOutstanding()).isEqualByComparingTo("80000");
    }
}
