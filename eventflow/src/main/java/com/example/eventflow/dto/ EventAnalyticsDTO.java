// src/main/java/com/example/eventflow/dto/EventAnalyticsDTO.java
package com.example.eventflow.dto;

public class EventAnalyticsDTO {
    private Long eventId;
    private String eventName;
    private Long totalRegistrations;
    private Long attendedCount;
    private Double attendancePercentage;
    private Double totalRevenue;
    
    public EventAnalyticsDTO() {}
    
    public EventAnalyticsDTO(Long eventId, String eventName, Long totalReg, Long attended) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.totalRegistrations = totalReg;
        this.attendedCount = attended;
        this.attendancePercentage = totalReg > 0 ? (attended * 100.0) / totalReg : 0.0;
    }
    
    // Getters and Setters
    public Long getEventId() { return eventId; }
    public void setEventId(Long id) { this.eventId = id; }
    
    public String getEventName() { return eventName; }
    public void setEventName(String name) { this.eventName = name; }
    
    public Long getTotalRegistrations() { return totalRegistrations; }
    public void setTotalRegistrations(Long count) { this.totalRegistrations = count; }
    
    public Long getAttendedCount() { return attendedCount; }
    public void setAttendedCount(Long count) { this.attendedCount = count; }
    
    public Double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(Double pct) { this.attendancePercentage = pct; }
    
    public Double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(Double revenue) { this.totalRevenue = revenue; }
}