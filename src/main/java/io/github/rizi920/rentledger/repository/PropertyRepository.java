package io.github.rizi920.rentledger.repository;

import io.github.rizi920.rentledger.domain.Property;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByOwnerIdOrderById(Long ownerId);
}
