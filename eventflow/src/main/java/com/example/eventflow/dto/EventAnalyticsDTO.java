package com.example.eventflow.dto;

/**
 * Data Transfer Object for Event Analytics
 * Contains metrics and statistics for a single event
 */
public class EventAnalyticsDTO {

    private Long eventId;
    private String eventName;
    private Long totalRegistrations;
    private Long attendedCount;

    // No-args constructor
    public EventAnalyticsDTO() {
    }

    // All-args constructor
    public EventAnalyticsDTO(Long eventId, String eventName, Long totalRegistrations, Long attendedCount) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.totalRegistrations = totalRegistrations;
        this.attendedCount = attendedCount;
    }

    // Getters and Setters
    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Long getTotalRegistrations() {
        return totalRegistrations;
    }

    public void setTotalRegistrations(Long totalRegistrations) {
        this.totalRegistrations = totalRegistrations;
    }

    public Long getAttendedCount() {
        return attendedCount;
    }

    public void setAttendedCount(Long attendedCount) {
        this.attendedCount = attendedCount;
    }

    public Double getAttendancePercentage() {
        if (totalRegistrations == null || totalRegistrations == 0) {
            return 0.0;
        }
        if (attendedCount == null) {
            return 0.0;
        }
        return (attendedCount * 100.0) / totalRegistrations;
    }
}
