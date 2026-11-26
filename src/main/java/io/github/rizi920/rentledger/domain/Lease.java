package io.github.rizi920.rentledger.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** A tenancy agreement on a property. A lease without an end date is open-ended. */
@Entity
public class Lease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Property property;

    @Column(nullable = false)
    private String tenantName;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyRent;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    protected Lease() {
    }

    public Lease(Property property, String tenantName, BigDecimal monthlyRent, LocalDate startDate, LocalDate endDate) {
        this.property = property;
        this.tenantName = tenantName;
        this.monthlyRent = monthlyRent;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /** True if any day of the given month falls inside the lease. */
    public boolean isActiveIn(YearMonth month) {
        boolean startedByMonthEnd = !startDate.isAfter(month.atEndOfMonth());
        boolean notEndedBeforeMonthStart = endDate == null || !endDate.isBefore(month.atDay(1));
        return startedByMonthEnd && notEndedBeforeMonthStart;
    }

    /** True if this lease and the given date range share at least one day. */
    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        boolean thisEndsBeforeOther = endDate != null && endDate.isBefore(otherStart);
        boolean otherEndsBeforeThis = otherEnd != null && otherEnd.isBefore(startDate);
        return !(thisEndsBeforeOther || otherEndsBeforeThis);
    }

    public Long getId() { return id; }
    public Property getProperty() { return property; }
    public String getTenantName() { return tenantName; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}
