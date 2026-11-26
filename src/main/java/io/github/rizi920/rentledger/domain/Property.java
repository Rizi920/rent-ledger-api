package io.github.rizi920.rentledger.domain;

import jakarta.persistence.*;

/** A rentable unit (house, flat, shop) belonging to one owner. */
@Entity
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Owner owner;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String city;

    protected Property() {
    }

    public Property(Owner owner, String label, String city) {
        this.owner = owner;
        this.label = label;
        this.city = city;
    }

    public Long getId() { return id; }
    public Owner getOwner() { return owner; }
    public String getLabel() { return label; }
    public String getCity() { return city; }
}
