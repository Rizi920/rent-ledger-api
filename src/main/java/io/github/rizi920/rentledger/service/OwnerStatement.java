package io.github.rizi920.rentledger.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** What an owner is told at the end of a month: rent due, collected, fee, payout and arrears. */
public record OwnerStatement(
        Long ownerId,
        String ownerName,
        YearMonth period,
        List<Line> lines,
        BigDecimal totalDue,
        BigDecimal totalCollected,
        BigDecimal managementFee,
        BigDecimal netPayout,
        BigDecimal totalOutstanding) {

    public record Line(
            Long leaseId,
            String property,
            String tenant,
            BigDecimal rentDue,
            BigDecimal collected,
            BigDecimal outstanding) {
    }
}
