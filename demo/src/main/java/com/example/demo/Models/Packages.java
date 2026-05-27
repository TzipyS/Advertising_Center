package com.example.demo.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table
public class Packages {

    @Id
    @Column(nullable = false)
    private int id;

    @Column(nullable = false)
    private int maxEntries;

    @Column(nullable = false)
    private int maxDays;

    public Packages() {
    }

    public Packages(int id, int maxEntries, int maxDays) {
        this.id = id;
        this.maxEntries = maxEntries;
        this.maxDays = maxDays;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMaxEntries() {
        return maxEntries;
    }

    public void setMaxEntries(int maxEntries) {
        this.maxEntries = maxEntries;
    }

    public int getMaxDays() {
        return maxDays;
    }

    public void setMaxDays(int maxDays) {
        this.maxDays = maxDays;
    }
}
