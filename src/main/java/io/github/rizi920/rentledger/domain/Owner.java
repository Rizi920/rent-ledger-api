package io.github.rizi920.rentledger.domain;

import jakarta.persistence.*;

/** A property owner whose rent the manager collects. */
@Entity
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    protected Owner() {
    }

    public Owner(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
