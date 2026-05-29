package dev.rukoni.quantumshield.sample;

import dev.rukoni.quantumshield.EphemeralSecure;
import dev.rukoni.quantumshield.jpa.EphemeralSecureStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String displayName;

    @EphemeralSecure
    @Convert(converter = EphemeralSecureStringConverter.class)
    @Column(name = "national_id", columnDefinition = "bytea")
    private String nationalId;

    protected Customer() {}

    public Customer(String displayName, String nationalId) {
        this.displayName = displayName;
        this.nationalId = nationalId;
    }

    public Long getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getNationalId() { return nationalId; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
}
