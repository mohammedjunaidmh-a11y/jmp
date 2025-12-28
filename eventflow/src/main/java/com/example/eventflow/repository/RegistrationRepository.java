// src/main/java/com/example/eventflow/repository/RegistrationRepository.java
package com.example.eventflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.eventflow.model.Registration;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    // Find all registrations for an event
    List<Registration> findByEventId(Long eventId);

    // Count registrations per event
    Long countByEventId(Long eventId);

    // Count attended registrations
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.attended = true")
    Long countAttendedByEventId(Long eventId);

    // Find by email (to prevent duplicate registrations)
    List<Registration> findByEventIdAndParticipantEmail(Long eventId, String email);
}