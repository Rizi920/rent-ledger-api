package io.github.rizi920.rentledger.service;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String what, Long id) {
        super(what + " " + id + " not found");
    }
}
