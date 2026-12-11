package org.example.config;

import org.example.model.Parcel;
import org.example.repo.ParcelRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ParcelRepository parcels;

    public DataSeeder(ParcelRepository parcels) {
        this.parcels = parcels;
    }

    @Override
    public void run(String... args) {
        if (parcels.count() > 0) return;
        parcels.save(new Parcel("PKG-1001", "DEL", "BLR", 2.5));
        parcels.save(new Parcel("PKG-1002", "BOM", "CCU", 11.0));
    }
}
