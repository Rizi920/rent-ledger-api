package io.github.rizi920.rentledger;

import io.github.rizi920.rentledger.domain.Lease;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class LeaseTest {

    private static Lease lease(String start, String end) {
        return new Lease(null, "Tenant", BigDecimal.TEN, LocalDate.parse(start), end == null ? null : LocalDate.parse(end));
    }

    @Test
    void activeInAnyMonthItTouches() {
        Lease lease = lease("2026-03-15", "2026-06-10");

        assertThat(lease.isActiveIn(YearMonth.of(2026, 2))).isFalse();
        assertThat(lease.isActiveIn(YearMonth.of(2026, 3))).isTrue();
        assertThat(lease.isActiveIn(YearMonth.of(2026, 6))).isTrue();
        assertThat(lease.isActiveIn(YearMonth.of(2026, 7))).isFalse();
    }

    @Test
    void openEndedLeaseStaysActive() {
        assertThat(lease("2026-01-01", null).isActiveIn(YearMonth.of(2030, 1))).isTrue();
    }

    @Test
    void detectsOverlappingDateRanges() {
        Lease lease = lease("2026-01-01", "2026-06-30");

        assertThat(lease.overlaps(LocalDate.parse("2026-06-30"), null)).isTrue();
        assertThat(lease.overlaps(LocalDate.parse("2026-07-01"), null)).isFalse();
        assertThat(lease.overlaps(LocalDate.parse("2025-01-01"), LocalDate.parse("2025-12-31"))).isFalse();
        assertThat(lease("2026-01-01", null).overlaps(LocalDate.parse("2027-01-01"), null)).isTrue();
    }
}
