package io.github.rizi920.rentledger.service;

import io.github.rizi920.rentledger.domain.Lease;
import io.github.rizi920.rentledger.domain.Owner;
import io.github.rizi920.rentledger.domain.Payment;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Pure calculation of an owner's monthly statement, kept free of persistence so it is easy to test. */
public class StatementCalculator {

    private final FeePolicy feePolicy;

    public StatementCalculator(FeePolicy feePolicy) {
        this.feePolicy = feePolicy;
    }

    public OwnerStatement calculate(Owner owner, YearMonth period, List<Lease> leases, List<Payment> payments) {
        Map<Long, BigDecimal> collectedByLease = payments.stream()
                .filter(p -> p.getPeriod().equals(period))
                .collect(Collectors.groupingBy(p -> p.getLease().getId(),
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));

        List<OwnerStatement.Line> lines = leases.stream()
                .filter(lease -> lease.isActiveIn(period))
                .sorted(Comparator.comparing(Lease::getId))
                .map(lease -> {
                    BigDecimal due = money(lease.getMonthlyRent());
                    BigDecimal collected = money(collectedByLease.getOrDefault(lease.getId(), BigDecimal.ZERO));
                    BigDecimal outstanding = due.subtract(collected).max(BigDecimal.ZERO);
                    return new OwnerStatement.Line(lease.getId(), lease.getProperty().getLabel(),
                            lease.getTenantName(), due, collected, outstanding);
                })
                .toList();

        BigDecimal totalDue = sum(lines, OwnerStatement.Line::rentDue);
        BigDecimal totalCollected = sum(lines, OwnerStatement.Line::collected);
        BigDecimal totalOutstanding = sum(lines, OwnerStatement.Line::outstanding);
        BigDecimal fee = feePolicy.feeFor(totalCollected);

        return new OwnerStatement(owner.getId(), owner.getName(), period, lines,
                totalDue, totalCollected, fee, totalCollected.subtract(fee), totalOutstanding);
    }

    private static BigDecimal sum(List<OwnerStatement.Line> lines,
                                  java.util.function.Function<OwnerStatement.Line, BigDecimal> field) {
        return lines.stream().map(field).reduce(money(BigDecimal.ZERO), BigDecimal::add);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
