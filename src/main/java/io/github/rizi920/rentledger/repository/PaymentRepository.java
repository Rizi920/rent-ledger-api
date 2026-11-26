package io.github.rizi920.rentledger.repository;

import io.github.rizi920.rentledger.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByLeaseIdOrderByPaidOn(Long leaseId);

    List<Payment> findByLeaseIdAndPeriod(Long leaseId, YearMonth period);

    List<Payment> findByLeaseIdInAndPeriod(Collection<Long> leaseIds, YearMonth period);
}
