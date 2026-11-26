package io.github.rizi920.rentledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RentLedgerApplication {
    public static void main(String[] args) {
        SpringApplication.run(RentLedgerApplication.class, args);
    }
}
