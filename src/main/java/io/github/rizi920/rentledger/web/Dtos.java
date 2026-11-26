package io.github.rizi920.rentledger.web;

import io.github.rizi920.rentledger.domain.Lease;
import io.github.rizi920.rentledger.domain.Owner;
import io.github.rizi920.rentledger.domain.Payment;
import io.github.rizi920.rentledger.domain.Property;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Request and response bodies. Entities are never exposed directly. */
public final class Dtos {

    private Dtos() {
    }

    public record CreateOwner(@NotBlank String name) {
    }

    public record OwnerView(Long id, String name) {
        static OwnerView of(Owner o) {
            return new OwnerView(o.getId(), o.getName());
        }
    }

    public record CreateProperty(@NotNull Long ownerId, @NotBlank String label, @NotBlank String city) {
    }

    public record PropertyView(Long id, Long ownerId, String label, String city) {
        static PropertyView of(Property p) {
            return new PropertyView(p.getId(), p.getOwner().getId(), p.getLabel(), p.getCity());
        }
    }

    public record CreateLease(@NotNull Long propertyId,
                              @NotBlank String tenantName,
                              @NotNull @DecimalMin(value = "0.01") BigDecimal monthlyRent,
                              @NotNull LocalDate startDate,
                              LocalDate endDate) {
    }

    public record LeaseView(Long id, Long propertyId, String tenantName, BigDecimal monthlyRent,
                            LocalDate startDate, LocalDate endDate) {
        static LeaseView of(Lease l) {
            return new LeaseView(l.getId(), l.getProperty().getId(), l.getTenantName(), l.getMonthlyRent(),
                    l.getStartDate(), l.getEndDate());
        }
    }

    public record RecordPayment(@NotNull YearMonth period,
                                @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
                                @NotNull @PastOrPresent LocalDate paidOn) {
    }

    public record PaymentView(Long id, Long leaseId, YearMonth period, BigDecimal amount, LocalDate paidOn) {
        static PaymentView of(Payment p) {
            return new PaymentView(p.getId(), p.getLease().getId(), p.getPeriod(), p.getAmount(), p.getPaidOn());
        }
    }
}
