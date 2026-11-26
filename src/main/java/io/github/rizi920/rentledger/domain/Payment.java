package io.github.rizi920.rentledger.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Rent received from a tenant for one month of a lease. */
@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Lease lease;

    /** The rent month this payment is for, which may differ from the day it was paid. */
    @Convert(converter = YearMonthConverter.class)
    @Column(name = "rent_period", nullable = false, length = 7)
    private YearMonth period;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate paidOn;

    protected Payment() {
    }

    public Payment(Lease lease, YearMonth period, BigDecimal amount, LocalDate paidOn) {
        this.lease = lease;
        this.period = period;
        this.amount = amount;
        this.paidOn = paidOn;
    }

    public Long getId() { return id; }
    public Lease getLease() { return lease; }
    public YearMonth getPeriod() { return period; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getPaidOn() { return paidOn; }
}
