// src/main/java/com/example/eventflow/controller/RegistrationController.java
package com.example.eventflow.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.eventflow.model.Event;
import com.example.eventflow.model.Registration;
import com.example.eventflow.repository.EventRepository;
import com.example.eventflow.repository.RegistrationRepository;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "*")
public class RegistrationController {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;

    public RegistrationController(RegistrationRepository regRepo, EventRepository eventRepo) {
        this.registrationRepository = regRepo;
        this.eventRepository = eventRepo;
    }

    @PostMapping
    public ResponseEntity<?> registerForEvent(@RequestBody Map<String, Object> payload) {
        try {
            Long eventId = Long.valueOf(payload.get("eventId").toString());
            String name = payload.get("name").toString();
            String email = payload.get("email").toString();

            // Check duplicate
            List<Registration> existing = registrationRepository
                    .findByEventIdAndParticipantEmail(eventId, email);
            if (!existing.isEmpty()) {
                return ResponseEntity.badRequest().body("Already registered");
            }

            Event event = eventRepository.findById(eventId)
                    .orElseThrow(() -> new RuntimeException("Event not found"));

            Registration registration = new Registration(event, name, email);
            registrationRepository.save(registration);

            return ResponseEntity.status(HttpStatus.CREATED).body(registration);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Registration>> getEventRegistrations(@PathVariable Long eventId) {
        return ResponseEntity.ok(registrationRepository.findByEventId(eventId));
    }

    @PutMapping("/{id}/attendance")
    public ResponseEntity<?> markAttendance(@PathVariable Long id,
            @RequestBody Map<String, Boolean> payload) {
        Registration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        reg.setAttended(payload.get("attended"));
        registrationRepository.save(reg);
        return ResponseEntity.ok(reg);
    }
}