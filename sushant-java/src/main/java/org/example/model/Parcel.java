package org.example.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "parcels")
public class Parcel {

    public enum Status { REGISTERED, IN_TRANSIT, DELIVERED }

    @Id
    private String id;
    private String origin;
    private String destination;
    private double weightKg;
    @Enumerated(EnumType.STRING)
    private Status status = Status.REGISTERED;
    private String currentHub;
    private Instant createdAt = Instant.now();

    protected Parcel() {}

    public Parcel(String id, String origin, String destination, double weightKg) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.weightKg = weightKg;
        this.currentHub = origin;
    }

    public String getId() { return id; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public double getWeightKg() { return weightKg; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getCurrentHub() { return currentHub; }
    public void setCurrentHub(String currentHub) { this.currentHub = currentHub; }
    public Instant getCreatedAt() { return createdAt; }
}
