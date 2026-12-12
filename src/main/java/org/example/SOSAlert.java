
package org.example;

import java.time.LocalDateTime;

public class SOSAlert {

    private int alertId;
    private String location;
    private String description;
    private Severity severity;
    private String status;
    private LocalDateTime alertTime;

    public SOSAlert(int alertId, String location,
                    String description, Severity severity,
                    String status, LocalDateTime alertTime) {

        this.alertId = alertId;
        this.location = location;
        this.description = description;
        this.severity = severity;
        this.status = status;
        this.alertTime = alertTime;
    }

    public SOSAlert(String location, String description,
                    Severity severity) {
        this(0, location, description, severity,
                "ACTIVE", LocalDateTime.now());
    }

    public int getAlertId() {
        return alertId;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAlertTime() {
        return alertTime;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    @Override
    public String toString() {
        return "Alert ID: " + alertId +
                " | Location: " + location +
                " | Description: " + description +
                " | Severity: " + severity +
                " | Status: " + status +
                " | Time: " + alertTime;
    }
}
