package com.example.demo;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ParkingAgent {

    private final SlotRepository repository;
    private final BookingHistoryRepository historyRepository;
    private final SimpMessagingTemplate messaging;

    public ParkingAgent(SlotRepository repository, BookingHistoryRepository historyRepository, SimpMessagingTemplate messaging) {
        this.repository = repository;
        this.historyRepository = historyRepository;
        this.messaging = messaging;
    }

    public AgentDecision book(BookingRequest request) {
        List<Slot> slots = repository.findAll();

        Slot slot;
        if (request.getSlotId() != null) {
            Optional<Slot> requestedSlot = slots.stream()
                    .filter(s -> request.getSlotId().equals(s.getId()) && request.getLocation().equals(s.getLocation()))
                    .findFirst();

            if (requestedSlot.isEmpty()) {
                String message = "Selected slot is not available for " + request.getLocation() + ".";
                messaging.convertAndSend("/topic/agent", message);
                return AgentDecision.failure(message);
            }

            slot = requestedSlot.get();
            if (slot.isBooked()) {
                String message = "That slot is already booked.";
                messaging.convertAndSend("/topic/agent", message);
                return AgentDecision.failure(message);
            }
        } else {
            Optional<Slot> candidate = slots.stream()
                    .filter(s -> !s.isBooked() && request.getLocation().equals(s.getLocation()))
                    .sorted(Comparator.comparingInt(Slot::getSlotNumber))
                    .findFirst();

            if (candidate.isEmpty()) {
                String message = "No free slot is available in " + request.getLocation() + ".";
                messaging.convertAndSend("/topic/agent", message);
                return AgentDecision.failure(message);
            }

            slot = candidate.get();
        }

        double rate = 50;
        boolean vip = "Ambulance".equalsIgnoreCase(request.getVehicleType()) || "Fire truck".equalsIgnoreCase(request.getVehicleType());
        double revenue = vip ? 0 : rate * request.getDuration();

        slot.setBooked(true);
        slot.setBookedBy(request.getName());
        slot.setLocation(request.getLocation());
        slot.setDuration(request.getDuration());
        slot.setNumberPlate(request.getNumberPlate());
        slot.setVehicleType(request.getVehicleType());
        slot.setRevenue(revenue);

        repository.save(slot);

        BookingHistory history = new BookingHistory(
                slot.getSlotNumber(),
                request.getLocation(),
                vip ? "VIP Booking" : "Booking",
                request.getName(),
                request.getVehicleType(),
                request.getDuration(),
                revenue
        );
        historyRepository.save(history);

        String agentMessage = String.format("Agent booked slot #%d for %s (%s) at %s.%s",
                slot.getSlotNumber(), request.getName(), request.getVehicleType(), request.getLocation(),
                vip ? " VIP/emergency booking is free." : "");

        messaging.convertAndSend("/topic/update", request.getLocation());
        messaging.convertAndSend("/topic/agent", agentMessage);

        return AgentDecision.success(slot.getId(), agentMessage);
    }

    public AgentDecision cancel(Long id) {
        Optional<Slot> optional = repository.findById(id);
        if (optional.isEmpty()) {
            String message = "Slot not found.";
            messaging.convertAndSend("/topic/agent", message);
            return AgentDecision.failure(message);
        }

        Slot slot = optional.get();
        int slotNumber = slot.getSlotNumber();
        String location = slot.getLocation();
        String name = slot.getBookedBy();
        String vehicleType = slot.getVehicleType();

        slot.setBooked(false);
        slot.setBookedBy(null);
        slot.setDuration(0);
        slot.setNumberPlate(null);
        slot.setVehicleType(null);
        slot.setRevenue(0);

        String locationTopic = location != null ? location : "refresh";
        repository.save(slot);

        BookingHistory history = new BookingHistory(
                slotNumber,
                location != null ? location : "Unknown",
                "Cancellation",
                name != null ? name : "Unknown",
                vehicleType != null ? vehicleType : "Unknown",
                0,
                0
        );
        historyRepository.save(history);

        String agentMessage = String.format("Agent released slot #%d.", slotNumber);
        messaging.convertAndSend("/topic/update", locationTopic);
        messaging.convertAndSend("/topic/agent", agentMessage);

        return AgentDecision.success(id, agentMessage);
    }

    public List<BookingHistory> getHistory(String location) {
        if (location == null || location.isEmpty() || "All".equalsIgnoreCase(location)) {
            return historyRepository.findAll();
        }
        return historyRepository.findByLocation(location);
    }
}
