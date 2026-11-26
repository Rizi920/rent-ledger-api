package io.github.rizi920.rentledger.service;

import io.github.rizi920.rentledger.domain.Lease;
import io.github.rizi920.rentledger.domain.Owner;
import io.github.rizi920.rentledger.domain.Payment;
import io.github.rizi920.rentledger.domain.Property;
import io.github.rizi920.rentledger.repository.LeaseRepository;
import io.github.rizi920.rentledger.repository.OwnerRepository;
import io.github.rizi920.rentledger.repository.PaymentRepository;
import io.github.rizi920.rentledger.repository.PropertyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional
public class LedgerService {

    private final OwnerRepository owners;
    private final PropertyRepository properties;
    private final LeaseRepository leases;
    private final PaymentRepository payments;
    private final StatementCalculator calculator;

    public LedgerService(OwnerRepository owners, PropertyRepository properties, LeaseRepository leases,
                         PaymentRepository payments, FeePolicy feePolicy) {
        this.owners = owners;
        this.properties = properties;
        this.leases = leases;
        this.payments = payments;
        this.calculator = new StatementCalculator(feePolicy);
    }

    public Owner createOwner(String name) {
        return owners.save(new Owner(name));
    }

    @Transactional(readOnly = true)
    public Owner getOwner(Long id) {
        return owners.findById(id).orElseThrow(() -> new NotFoundException("Owner", id));
    }

    public Property addProperty(Long ownerId, String label, String city) {
        return properties.save(new Property(getOwner(ownerId), label, city));
    }

    @Transactional(readOnly = true)
    public List<Property> propertiesOf(Long ownerId) {
        getOwner(ownerId);
        return properties.findByOwnerIdOrderById(ownerId);
    }

    public Lease startLease(Long propertyId, String tenantName, BigDecimal monthlyRent,
                            LocalDate startDate, LocalDate endDate) {
        Property property = properties.findById(propertyId)
                .orElseThrow(() -> new NotFoundException("Property", propertyId));
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        boolean overlapping = leases.findByPropertyId(propertyId).stream()
                .anyMatch(existing -> existing.overlaps(startDate, endDate));
        if (overlapping) {
            throw new LedgerRuleException("Property " + propertyId + " already has a lease in that period");
        }
        return leases.save(new Lease(property, tenantName, monthlyRent, startDate, endDate));
    }

    @Transactional(readOnly = true)
    public Lease getLease(Long id) {
        return leases.findById(id).orElseThrow(() -> new NotFoundException("Lease", id));
    }

    /**
     * Records rent for one month of a lease. Partial payments are allowed, but the month's total
     * may not exceed the monthly rent and the month must fall inside the lease.
     */
    public Payment recordPayment(Long leaseId, YearMonth period, BigDecimal amount, LocalDate paidOn) {
        Lease lease = getLease(leaseId);
        if (!lease.isActiveIn(period)) {
            throw new LedgerRuleException("Lease " + leaseId + " is not active in " + period);
        }
        BigDecimal alreadyPaid = payments.findByLeaseIdAndPeriod(leaseId, period).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = lease.getMonthlyRent().subtract(alreadyPaid);
        if (amount.compareTo(remaining) > 0) {
            throw new LedgerRuleException("Payment of " + amount + " exceeds the " + remaining
                    + " still due for " + period);
        }
        return payments.save(new Payment(lease, period, amount, paidOn));
    }

    @Transactional(readOnly = true)
    public List<Payment> paymentsFor(Long leaseId) {
        getLease(leaseId);
        return payments.findByLeaseIdOrderByPaidOn(leaseId);
    }

    @Transactional(readOnly = true)
    public OwnerStatement statement(Long ownerId, YearMonth period) {
        Owner owner = getOwner(ownerId);
        List<Lease> ownerLeases = leases.findByPropertyOwnerId(ownerId);
        List<Long> leaseIds = ownerLeases.stream().map(Lease::getId).toList();
        List<Payment> monthPayments = leaseIds.isEmpty() ? List.of()
                : payments.findByLeaseIdInAndPeriod(leaseIds, period);
        return calculator.calculate(owner, period, ownerLeases, monthPayments);
    }
}
