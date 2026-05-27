package com.example.demo.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

import java.time.LocalDateTime;

@Entity
public class Advertisement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creationDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_email", referencedColumnName = "email", nullable = false)
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "package_id", referencedColumnName = "id", nullable = false)
    private Packages adPackage;

    @Column(nullable = false)
    private int currentEntries = 0;

    @Column(nullable = false)
    private int zoneNumber;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(nullable = false)
    private String imageName;

    public Advertisement() {
    }

    public Advertisement(Long id, LocalDateTime creationDate, Packages adPackage, Customer customer, int currentEntries, int zoneNumber, boolean isActive, String imageName) {
        this.id = id;
        this.creationDate = creationDate;
        this.adPackage = adPackage;
        this.customer = customer;
        this.currentEntries = currentEntries;
        this.zoneNumber = zoneNumber;
        this.isActive = isActive;
        this.imageName = imageName;
    }

    @PrePersist
    public void prePersist() {
        if (creationDate == null) {
            creationDate = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Packages getAdPackage() {
        return adPackage;
    }

    public void setAdPackage(Packages adPackage) {
        this.adPackage = adPackage;
    }

    public int getCurrentEntries() {
        return currentEntries;
    }

    public void setCurrentEntries(int currentEntries) {
        this.currentEntries = currentEntries;
    }

    public int getZoneNumber() {
        return zoneNumber;
    }

    public void setZoneNumber(int zoneNumber) {
        this.zoneNumber = zoneNumber;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
