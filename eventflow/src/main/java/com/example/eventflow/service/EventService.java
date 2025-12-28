package com.example.eventflow.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.eventflow.dto.AnalyticsDTO;
import com.example.eventflow.dto.EventDTO;
import com.example.eventflow.dto.ParticipantDTO;
import com.example.eventflow.model.Event;
import com.example.eventflow.model.Participant;
import com.example.eventflow.repository.EventRepository;

/**
 * Service layer for Event business logic
 * Handles all event-related operations and analytics
 */
@Service
@Transactional
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);
    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<EventDTO> getAllEvents() {
        log.debug("Fetching all events");
        return eventRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("null")
    public EventDTO getEventById(@NonNull Long id) {
        log.debug("Fetching event with ID: {}", id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with ID: " + id));
        return convertToDTO(event);
    }

    @SuppressWarnings("null")
    public EventDTO createEvent(@NonNull EventDTO eventDTO) {
        log.info("Creating new event: {}", eventDTO.getName());

        Event event = convertToEntity(eventDTO);

        if (event.getCreatedAt() == null) {
            event.setCreatedAt(LocalDate.now());
        }
        if (event.getUpdatedAt() == null) {
            event.setUpdatedAt(LocalDate.now());
        }

        if (event.getParticipants() != null) {
            for (Participant participant : event.getParticipants()) {
                participant.setEvent(event);
            }
        }

        Event savedEvent = eventRepository.save(event);
        log.info("Event created with ID: {}", savedEvent.getId());

        return convertToDTO(savedEvent);
    }

    public EventDTO updateEvent(@NonNull Long id, @NonNull EventDTO eventDTO) {
        log.info("Updating event with ID: {}", id);

        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with ID: " + id));

        updateEventFields(existingEvent, eventDTO);
        existingEvent.setUpdatedAt(LocalDate.now());

        if (eventDTO.getParticipants() != null) {
            existingEvent.getParticipants().clear();

            for (ParticipantDTO pDto : eventDTO.getParticipants()) {
                Participant participant = Participant.builder()
                        .name(pDto.getName())
                        .role(pDto.getRole())
                        .event(existingEvent)
                        .build();
                existingEvent.getParticipants().add(participant);
            }
        }

        Event updatedEvent = eventRepository.save(existingEvent);
        log.info("Event updated successfully: {}", id);

        return convertToDTO(updatedEvent);
    }

    public void deleteEvent(@NonNull Long id) {
        log.info("Deleting event with ID: {}", id);

        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Event not found with ID: " + id);
        }

        eventRepository.deleteById(id);
        log.info("Event deleted successfully: {}", id);
    }

    public List<EventDTO> searchEvents(String query) {
        log.debug("Searching events with query: {}", query);

        if (query == null || query.trim().isEmpty()) {
            return getAllEvents();
        }

        String searchQuery = query.trim();

        List<Event> events = eventRepository.findByNameContainingIgnoreCase(searchQuery);

        if (events.isEmpty()) {
            events = eventRepository.findAll().stream()
                    .filter(event -> (event.getLocation() != null
                            && event.getLocation().toLowerCase().contains(searchQuery.toLowerCase())) ||
                            (event.getType() != null
                                    && event.getType().toLowerCase().contains(searchQuery.toLowerCase()))
                            ||
                            (event.getDescription() != null
                                    && event.getDescription().toLowerCase().contains(searchQuery.toLowerCase())))
                    .collect(Collectors.toList());
        }

        log.debug("Found {} events matching '{}'", events.size(), query);

        return events.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AnalyticsDTO getAnalytics() {
        log.debug("Calculating analytics");

        List<Event> allEvents = eventRepository.findAll();

        if (allEvents.isEmpty()) {
            return createEmptyAnalytics();
        }

        Double totalBudget = eventRepository.getTotalBudget();
        Integer totalAttendees = eventRepository.getTotalAttendees();

        double safeTotalBudget = Objects.requireNonNullElse(totalBudget, 0.0);
        int safeTotalAttendees = Objects.requireNonNullElse(totalAttendees, 0);

        Long upcomingEvents = eventRepository.countByStatus("Upcoming");
        Long completedEvents = eventRepository.countByStatus("Completed");
        Long inProgressEvents = eventRepository.countByStatus("In Progress");
        Long cancelledEvents = eventRepository.countByStatus("Cancelled");

        long safeUpcomingEvents = Objects.requireNonNullElse(upcomingEvents, 0L);
        long safeCompletedEvents = Objects.requireNonNullElse(completedEvents, 0L);
        long safeInProgressEvents = Objects.requireNonNullElse(inProgressEvents, 0L);
        long safeCancelledEvents = Objects.requireNonNullElse(cancelledEvents, 0L);

        long totalNonCancelled = safeUpcomingEvents + safeCompletedEvents + safeInProgressEvents;
        Double successRate = totalNonCancelled > 0
                ? (safeCompletedEvents * 100.0) / totalNonCancelled
                : 0.0;

        Map<String, Long> eventsByType = allEvents.stream()
                .collect(Collectors.groupingBy(Event::getType, Collectors.counting()));

        Map<String, Double> budgetByType = allEvents.stream()
                .collect(Collectors.groupingBy(
                        Event::getType,
                        Collectors.summingDouble(event -> Objects.requireNonNullElse(event.getBudget(), 0.0))));

        Map<String, Long> eventsByMonth = allEvents.stream()
                .filter(event -> event.getEventDate() != null)
                .collect(Collectors.groupingBy(
                        event -> event.getEventDate().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.counting()));

        Map<String, Double> budgetByMonth = allEvents.stream()
                .filter(event -> event.getEventDate() != null)
                .collect(Collectors.groupingBy(
                        event -> event.getEventDate().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.summingDouble(event -> Objects.requireNonNullElse(event.getBudget(), 0.0))));

        return AnalyticsDTO.builder()
                .totalBudget(safeTotalBudget)
                .totalAttendees(safeTotalAttendees)
                .totalEvents((long) allEvents.size())
                .upcomingEvents(safeUpcomingEvents)
                .completedEvents(safeCompletedEvents)
                .inProgressEvents(safeInProgressEvents)
                .cancelledEvents(safeCancelledEvents)
                .averageBudget(!allEvents.isEmpty() ? safeTotalBudget / allEvents.size() : 0.0)
                .averageAttendees(!allEvents.isEmpty() ? (double) safeTotalAttendees / allEvents.size() : 0.0)
                .eventsByType(eventsByType)
                .budgetByType(budgetByType)
                .eventsByMonth(eventsByMonth)
                .budgetByMonth(budgetByMonth)
                .successRate(successRate)
                .build();
    }

    private AnalyticsDTO createEmptyAnalytics() {
        return AnalyticsDTO.builder()
                .totalBudget(0.0)
                .totalAttendees(0)
                .totalEvents(0L)
                .upcomingEvents(0L)
                .completedEvents(0L)
                .inProgressEvents(0L)
                .cancelledEvents(0L)
                .averageBudget(0.0)
                .averageAttendees(0.0)
                .eventsByType(new HashMap<>())
                .budgetByType(new HashMap<>())
                .eventsByMonth(new HashMap<>())
                .budgetByMonth(new HashMap<>())
                .successRate(0.0)
                .build();
    }

    private EventDTO convertToDTO(Event event) {
        if (event == null) {
            return null;
        }

        List<ParticipantDTO> participantDTOs = new ArrayList<>();
        if (event.getParticipants() != null) {
            participantDTOs = event.getParticipants().stream()
                    .map(this::convertParticipantToDTO)
                    .collect(Collectors.toList());
        }

        return EventDTO.builder()
                .id(event.getId())
                .name(event.getName())
                .eventDate(event.getEventDate())
                .eventTime(event.getEventTime())
                .location(event.getLocation())
                .type(event.getType())
                .budget(event.getBudget())
                .status(event.getStatus())
                .attendees(event.getAttendees())
                .description(event.getDescription())
                .contactEmail(event.getContactEmail())
                .participants(participantDTOs)
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }

    private Event convertToEntity(EventDTO dto) {
        if (dto == null) {
            return null;
        }

        Event event = Event.builder()
                .name(dto.getName())
                .eventDate(dto.getEventDate())
                .eventTime(dto.getEventTime())
                .location(dto.getLocation())
                .type(dto.getType())
                .budget(dto.getBudget())
                .status(dto.getStatus())
                .attendees(dto.getAttendees())
                .description(dto.getDescription())
                .contactEmail(dto.getContactEmail())
                .participants(new ArrayList<>())
                .build();

        if (dto.getParticipants() != null && !dto.getParticipants().isEmpty()) {
            for (ParticipantDTO participantDTO : dto.getParticipants()) {
                Participant participant = Participant.builder()
                        .name(participantDTO.getName())
                        .role(participantDTO.getRole())
                        .event(event)
                        .build();
                event.getParticipants().add(participant);
            }
        }

        return event;
    }

    private void updateEventFields(Event event, EventDTO dto) {
        if (event == null || dto == null) {
            return;
        }

        event.setName(dto.getName());
        event.setEventDate(dto.getEventDate());
        event.setEventTime(dto.getEventTime());
        event.setLocation(dto.getLocation());
        event.setType(dto.getType());
        event.setBudget(dto.getBudget());
        event.setStatus(dto.getStatus());
        event.setAttendees(dto.getAttendees());
        event.setDescription(dto.getDescription());
        event.setContactEmail(dto.getContactEmail());
    }

    private ParticipantDTO convertParticipantToDTO(Participant participant) {
        if (participant == null) {
            return null;
        }

        return ParticipantDTO.builder()
                .id(participant.getId())
                .name(participant.getName())
                .role(participant.getRole())
                .build();
    }
}
