package org.example.service;

import org.example.model.Parcel;
import org.example.repo.ParcelRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ParcelService {

    public record Tracking(Parcel parcel, RoutingService.Route route) {}

    private final ParcelRepository parcels;
    private final RoutingService routing;

    public ParcelService(ParcelRepository parcels, RoutingService routing) {
        this.parcels = parcels;
        this.routing = routing;
    }

    @Transactional
    public Parcel register(String origin, String destination, double weightKg) {
        if (weightKg <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "weightKg must be positive");
        routing.shortest(origin, destination)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "no route between hubs"));
        String id = "PKG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return parcels.save(new Parcel(id, origin, destination, weightKg));
    }

    public Parcel require(String id) {
        return parcels.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "parcel not found"));
    }

    public Tracking track(String id) {
        Parcel p = require(id);
        var route = routing.shortest(p.getCurrentHub(), p.getDestination()).orElseThrow();
        return new Tracking(p, route);
    }

    /** Moves the parcel one hop along its remaining shortest route and records the scan. */
    @Transactional
    public Tracking advance(String id) {
        Parcel p = require(id);
        if (p.getStatus() == Parcel.Status.DELIVERED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "parcel already delivered");
        }
        var route = routing.shortest(p.getCurrentHub(), p.getDestination()).orElseThrow();
        String next = route.hops().get(1);
        p.setCurrentHub(next);
        boolean done = next.equals(p.getDestination());
        p.setStatus(done ? Parcel.Status.DELIVERED : Parcel.Status.IN_TRANSIT);
        parcels.save(p);
        return track(id);
    }
}
