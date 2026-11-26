package io.github.rizi920.rentledger.service;

/** A request that is valid on its own but breaks a ledger rule, such as overlapping leases. */
public class LedgerRuleException extends RuntimeException {
    public LedgerRuleException(String message) {
        super(message);
    }
}
