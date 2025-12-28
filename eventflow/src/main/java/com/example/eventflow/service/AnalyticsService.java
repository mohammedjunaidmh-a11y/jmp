// src/main/java/com/example/eventflow/service/AnalyticsService.java
package com.example.eventflow.service;

import com.example.eventflow.dto.EventAnalyticsDTO;
import com.example.eventflow.model.Event;
import com.example.eventflow.model.Registration;
import com.example.eventflow.repository.EventRepository;
import com.example.eventflow.repository.RegistrationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public AnalyticsService(EventRepository eventRepo, RegistrationRepository regRepo) {
        this.eventRepository = eventRepo;
        this.registrationRepository = regRepo;
    }

    // Get analytics for single event
    public EventAnalyticsDTO getEventAnalytics(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Long totalReg = registrationRepository.countByEventId(eventId);
        Long attended = registrationRepository.countAttendedByEventId(eventId);

        return new EventAnalyticsDTO(eventId, event.getName(), totalReg, attended);
    }

    // Get analytics for all events
    public List<EventAnalyticsDTO> getAllEventsAnalytics() {
        List<Event> events = eventRepository.findAll();

        return events.stream().map(event -> {
            Long totalReg = registrationRepository.countByEventId(event.getId());
            Long attended = registrationRepository.countAttendedByEventId(event.getId());
            return new EventAnalyticsDTO(event.getId(), event.getName(), totalReg, attended);
        }).collect(Collectors.toList());
    }

    // Get most popular events (by registration count)
    public List<EventAnalyticsDTO> getMostPopularEvents(int limit) {
        return getAllEventsAnalytics().stream()
                .sorted((a, b) -> Long.compare(b.getTotalRegistrations(), a.getTotalRegistrations()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Mark attendance
    public void markAttendance(Long registrationId, boolean attended) {
        Registration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        reg.setAttended(attended);
        registrationRepository.save(reg);
    }
}