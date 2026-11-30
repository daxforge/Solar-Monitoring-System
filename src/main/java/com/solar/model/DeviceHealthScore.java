package com.solar.model;

import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;

/**
 * Health score metric breakdown (0 - 100%) computed dynamically for hardware devices.
 */
public class DeviceHealthScore {
    private Long deviceId;
    private String deviceCode;
    private String deviceName;
    private DeviceType deviceType;
    private DeviceStatus deviceStatus;

    private int overallScore;          // 0 to 100
    private String ratingLabel;        // "Optimal", "Good", "Degraded", "Critical"
    private String ratingColor;        // hex/css variable

    private int statusScore;           // max 40
    private int alertScore;            // max 30
    private int telemetryScore;        // max 20
    private int performanceScore;      // max 10

    private int activeAlertCount;
    private Long lastSeenMinutesAgo;

    public DeviceHealthScore() {}

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public DeviceStatus getDeviceStatus() {
        return deviceStatus;
    }

    public void setDeviceStatus(DeviceStatus deviceStatus) {
        this.deviceStatus = deviceStatus;
    }

    public int getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(int overallScore) {
        this.overallScore = overallScore;
    }

    public String getRatingLabel() {
        return ratingLabel;
    }

    public void setRatingLabel(String ratingLabel) {
        this.ratingLabel = ratingLabel;
    }

    public String getRatingColor() {
        return ratingColor;
    }

    public void setRatingColor(String ratingColor) {
        this.ratingColor = ratingColor;
    }

    public int getStatusScore() {
        return statusScore;
    }

    public void setStatusScore(int statusScore) {
        this.statusScore = statusScore;
    }

    public int getAlertScore() {
        return alertScore;
    }

    public void setAlertScore(int alertScore) {
        this.alertScore = alertScore;
    }

    public int getTelemetryScore() {
        return telemetryScore;
    }

    public void setTelemetryScore(int telemetryScore) {
        this.telemetryScore = telemetryScore;
    }

    public int getPerformanceScore() {
        return performanceScore;
    }

    public void setPerformanceScore(int performanceScore) {
        this.performanceScore = performanceScore;
    }

    public int getActiveAlertCount() {
        return activeAlertCount;
    }

    public void setActiveAlertCount(int activeAlertCount) {
        this.activeAlertCount = activeAlertCount;
    }

    public Long getLastSeenMinutesAgo() {
        return lastSeenMinutesAgo;
    }

    public void setLastSeenMinutesAgo(Long lastSeenMinutesAgo) {
        this.lastSeenMinutesAgo = lastSeenMinutesAgo;
    }
}
