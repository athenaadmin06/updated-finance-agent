package org.example.web;

import org.example.model.Parcel;
import org.example.security.TokenCodec;
import org.example.service.ParcelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class ParcelController {

    public record RegisterRequest(String origin, String destination, double weightKg) {}

    private final ParcelService service;
    private final TokenCodec codec;

    public ParcelController(ParcelService service, TokenCodec codec) {
        this.service = service;
        this.codec = codec;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/api/parcels")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        Parcel p = service.register(req.origin(), req.destination(), req.weightKg());
        return Map.of("id", p.getId(), "status", p.getStatus(), "token", codec.issue(p.getId()));
    }

    @GetMapping("/api/tokens")
    public Map<String, String> token(@RequestParam("parcel") String id) {
        service.require(id);
        return Map.of("parcel", id, "token", codec.issue(id));
    }

    @GetMapping("/api/parcels/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        return view(service.track(id));
    }

    @PostMapping("/api/parcels/{id}/advance")
    public Map<String, Object> advance(@PathVariable String id) {
        return view(service.advance(id));
    }

    private static Map<String, Object> view(ParcelService.Tracking t) {
        Parcel p = t.parcel();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", p.getId());
        out.put("origin", p.getOrigin());
        out.put("destination", p.getDestination());
        out.put("weightKg", p.getWeightKg());
        out.put("status", p.getStatus());
        out.put("currentHub", p.getCurrentHub());
        out.put("remainingRoute", t.route().hops());
        out.put("etaHours", t.route().totalHours());
        return out;
    }
}
