package io.github.rizi920.rentledger.repository;

import io.github.rizi920.rentledger.domain.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
}
