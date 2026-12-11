package org.example.service;

import org.springframework.stereotype.Service;

import java.util.*;

/** Dijkstra shortest-transit-time routing over a fixed in-memory hub network. */
@Service
public class RoutingService {

    public record Route(List<String> hops, int totalHours) {}

    private record Edge(String to, int hours) {}

    private final Map<String, List<Edge>> graph = new HashMap<>();

    public RoutingService() {
        String[][] lanes = {
                {"DEL", "BOM", "6"}, {"DEL", "HYD", "5"}, {"DEL", "CCU", "8"},
                {"BOM", "BLR", "4"}, {"BOM", "HYD", "3"},
                {"HYD", "BLR", "2"}, {"HYD", "MAA", "3"},
                {"BLR", "MAA", "3"}, {"MAA", "CCU", "7"}
        };
        for (String[] l : lanes) {
            int h = Integer.parseInt(l[2]);
            graph.computeIfAbsent(l[0], k -> new ArrayList<>()).add(new Edge(l[1], h));
            graph.computeIfAbsent(l[1], k -> new ArrayList<>()).add(new Edge(l[0], h));
        }
    }

    public Optional<Route> shortest(String from, String to) {
        if (!graph.containsKey(from) || !graph.containsKey(to)) return Optional.empty();

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<Map.Entry<String, Integer>> pq = new PriorityQueue<>(Map.Entry.comparingByValue());
        dist.put(from, 0);
        pq.add(Map.entry(from, 0));

        while (!pq.isEmpty()) {
            var cur = pq.poll();
            String node = cur.getKey();
            if (cur.getValue() > dist.getOrDefault(node, Integer.MAX_VALUE)) continue;
            if (node.equals(to)) break;
            for (Edge e : graph.get(node)) {
                int nd = cur.getValue() + e.hours();
                if (nd < dist.getOrDefault(e.to(), Integer.MAX_VALUE)) {
                    dist.put(e.to(), nd);
                    prev.put(e.to(), node);
                    pq.add(Map.entry(e.to(), nd));
                }
            }
        }
        if (!dist.containsKey(to)) return Optional.empty();

        LinkedList<String> path = new LinkedList<>();
        for (String at = to; at != null; at = prev.get(at)) path.addFirst(at);
        return Optional.of(new Route(List.copyOf(path), dist.get(to)));
    }
}
