package io.github.rizi920.rentledger.repository;

import io.github.rizi920.rentledger.domain.Lease;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaseRepository extends JpaRepository<Lease, Long> {
    List<Lease> findByPropertyId(Long propertyId);

    List<Lease> findByPropertyOwnerId(Long ownerId);
}
