package PharmaTrack;

import java.util.*;

public class RouteOptimizer {
    private final Map<String, List<Edge>> graph = new HashMap<>();

    private static class Edge {
        String to;
        int distance;
        Edge(String to, int distance) { this.to = to; this.distance = distance; }
    }

    public void addLocation(String name) {
        graph.putIfAbsent(name, new ArrayList<>());
    }

    public void addRoute(String from, String to, int distance) {
        graph.get(from).add(new Edge(to, distance));
        graph.get(to).add(new Edge(from, distance));
    }

    public List<String> findShortestRoute(String from, String to) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<Map.Entry<String, Integer>> pq =
            new PriorityQueue<>(Map.Entry.comparingByValue());

        for (String loc : graph.keySet()) dist.put(loc, Integer.MAX_VALUE);
        dist.put(from, 0);
        pq.offer(new AbstractMap.SimpleEntry<>(from, 0));

        while (!pq.isEmpty()) {
            String current = pq.poll().getKey();
            if (current.equals(to)) break;
            for (Edge edge : graph.get(current)) {
                int newDist = dist.get(current) + edge.distance;
                if (newDist < dist.get(edge.to)) {
                    dist.put(edge.to, newDist);
                    prev.put(edge.to, current);
                    pq.offer(new AbstractMap.SimpleEntry<>(edge.to, newDist));
                }
            }
        }

        List<String> route = new ArrayList<>();
        String current = to;
        while (prev.containsKey(current)) {
            route.add(current);
            current = prev.get(current);
        }
        route.add(from);
        Collections.reverse(route);
        return route;
    }

    public void initializeDefaultRoutes() {
        addLocation("Warehouse");
        addLocation("City Hospital");
        addLocation("Downtown Pharmacy");
        addLocation("North Pharmacy");
        addLocation("South Pharmacy");
        addRoute("Warehouse", "City Hospital", 10);
        addRoute("Warehouse", "Downtown Pharmacy", 8);
        addRoute("City Hospital", "North Pharmacy", 5);
        addRoute("Downtown Pharmacy", "South Pharmacy", 6);
        addRoute("North Pharmacy", "South Pharmacy", 7);
        addRoute("City Hospital", "South Pharmacy", 9);
    }
}