package com.example.demo;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
public class SlotController {

    private final SlotRepository repo;
    private final SimpMessagingTemplate messaging;
    private final ParkingAgent agent;

    public SlotController(SlotRepository repo, SimpMessagingTemplate messaging, ParkingAgent agent) {
        this.repo = repo;
        this.messaging = messaging;
        this.agent = agent;
    }

    private int getLimit(String location) {
        switch (location) {
            case "Mall": return 100;
            case "Hospital": return 70;
            case "Airport": return 150;
            default: return 50;
        }
    }

    // 🔹 Get slots per location
    @GetMapping("/slots")
    public List<Slot> getSlots(@RequestParam String location) {

        int limit = getLimit(location);
        List<Slot> all = repo.findAll().stream()
                .filter(s -> location.equals(s.getLocation()))
                .sorted(Comparator.comparingInt(Slot::getSlotNumber))
                .collect(Collectors.toList());

        for (int i = all.size() + 1; i <= limit; i++) {
            Slot s = new Slot();
            s.setSlotNumber(i);
            s.setBooked(false);
            s.setLocation(location);
            repo.save(s);
        }

        return repo.findAll().stream()
                .filter(s -> location.equals(s.getLocation()))
                .sorted(Comparator.comparingInt(Slot::getSlotNumber))
                .collect(Collectors.toList());
    }

    // 🔹 BOOK
    @PostMapping("/book/{id}")
    public String book(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String location,
            @RequestParam int duration,
            @RequestParam String numberPlate
    ) {

        Slot s = repo.findById(id).orElseThrow();

        if (s.isBooked()) return "Already booked";

        double rate = 50;
        double revenue = rate * duration;

        s.setBooked(true);
        s.setBookedBy(name);
        s.setLocation(location);
        s.setDuration(duration);
        s.setNumberPlate(numberPlate);
        s.setRevenue(revenue);

        repo.save(s);

        // 🔥 REAL-TIME UPDATE
        messaging.convertAndSend("/topic/update", location);

        return "Booked";
    }

    // 🔹 CANCEL
    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id) {

        Slot s = repo.findById(id).orElseThrow();

        s.setBooked(false);
        s.setBookedBy(null);
        s.setDuration(0);
        s.setNumberPlate(null);
        s.setRevenue(0);

        String locationTopic = s.getLocation() != null ? s.getLocation() : "refresh";
        repo.save(s);

        messaging.convertAndSend("/topic/update", locationTopic);

        return "Cancelled";
    }

    // 🔹 AGENT BOOKING
    @PostMapping("/agent/book")
    public AgentDecision agentBook(@RequestBody BookingRequest request) {
        return agent.book(request);
    }

    @PostMapping("/agent/cancel/{id}")
    public AgentDecision agentCancel(@PathVariable Long id) {
        return agent.cancel(id);
    }

    @GetMapping("/history")
    public List<BookingHistory> history(@RequestParam(defaultValue = "All") String location) {
        List<BookingHistory> all = agent.getHistory(location);
        all.sort(Comparator.comparing(BookingHistory::getCreatedAt).reversed());
        return all;
    }

    @GetMapping("/heatmap")
    public List<Map<String, Object>> heatmap() {
        List<String> locations = Arrays.asList("Mall", "Hospital", "Airport");
        List<Map<String, Object>> result = new ArrayList<>();
        for (String location : locations) {
            int total = getLimit(location);
            long booked = repo.findAll().stream()
                    .filter(s -> location.equals(s.getLocation()) && s.isBooked())
                    .count();
            double occupancy = total == 0 ? 0 : (booked * 100.0) / total;
            Map<String, Object> map = new HashMap<>();
            map.put("location", location);
            map.put("booked", booked);
            map.put("free", total - booked);
            map.put("occupancy", occupancy);
            result.add(map);
        }
        return result;
    }

    // 🔹 STATS
    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestParam String location) {

        int total = getLimit(location);

        List<Slot> all = repo.findAll().stream()
                .filter(s -> location.equals(s.getLocation()))
                .collect(Collectors.toList());

        long booked = all.stream()
                .filter(Slot::isBooked)
                .count();

        double revenue = all.stream()
                .mapToDouble(Slot::getRevenue)
                .sum();

        Map<String, Object> map = new HashMap<>();
        map.put("free", total - booked);
        map.put("total", total);
        map.put("occupancy", (booked * 100.0) / total);
        map.put("revenue", revenue);
        map.put("bookings", booked);

        return map;
    }
}