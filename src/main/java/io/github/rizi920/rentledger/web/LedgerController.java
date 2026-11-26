package io.github.rizi920.rentledger.web;

import io.github.rizi920.rentledger.service.LedgerService;
import io.github.rizi920.rentledger.service.OwnerStatement;
import io.github.rizi920.rentledger.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api")
public class LedgerController {

    private final LedgerService ledger;

    public LedgerController(LedgerService ledger) {
        this.ledger = ledger;
    }

    @PostMapping("/owners")
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerView createOwner(@Valid @RequestBody CreateOwner body) {
        return OwnerView.of(ledger.createOwner(body.name()));
    }

    @GetMapping("/owners/{id}")
    public OwnerView owner(@PathVariable Long id) {
        return OwnerView.of(ledger.getOwner(id));
    }

    @GetMapping("/owners/{id}/properties")
    public List<PropertyView> properties(@PathVariable Long id) {
        return ledger.propertiesOf(id).stream().map(PropertyView::of).toList();
    }

    /** Monthly statement, e.g. {@code /api/owners/1/statements/2026-11}. */
    @GetMapping("/owners/{id}/statements/{period}")
    public OwnerStatement statement(@PathVariable Long id, @PathVariable YearMonth period) {
        return ledger.statement(id, period);
    }

    @PostMapping("/properties")
    @ResponseStatus(HttpStatus.CREATED)
    public PropertyView addProperty(@Valid @RequestBody CreateProperty body) {
        return PropertyView.of(ledger.addProperty(body.ownerId(), body.label(), body.city()));
    }

    @PostMapping("/leases")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaseView startLease(@Valid @RequestBody CreateLease body) {
        return LeaseView.of(ledger.startLease(body.propertyId(), body.tenantName(), body.monthlyRent(),
                body.startDate(), body.endDate()));
    }

    @GetMapping("/leases/{id}")
    public LeaseView lease(@PathVariable Long id) {
        return LeaseView.of(ledger.getLease(id));
    }

    @PostMapping("/leases/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentView recordPayment(@PathVariable Long id, @Valid @RequestBody RecordPayment body) {
        return PaymentView.of(ledger.recordPayment(id, body.period(), body.amount(), body.paidOn()));
    }

    @GetMapping("/leases/{id}/payments")
    public List<PaymentView> payments(@PathVariable Long id) {
        return ledger.paymentsFor(id).stream().map(PaymentView::of).toList();
    }
}
