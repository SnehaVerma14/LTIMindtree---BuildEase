package com.examly.springapp.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "error_logs")
public class ErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "error_level", nullable = false)
    private String errorLevel; // e.g., ERROR, WARN, INFO

    @Column(name = "error_type", nullable = false)
    private String errorType; // e.g., Validation, System, Database

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "timestamp", nullable = false)
    private Date timestamp;

    @Column(name = "user_identifier")
    private String userIdentifier; // e.g., email, username, userId

    @Column(name = "service_name")
    private String serviceName; // e.g., AuthService, PaymentService

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getErrorLevel() {
        return errorLevel;
    }

    public void setErrorLevel(String errorLevel) {
        this.errorLevel = errorLevel;
    }

    public String getErrorType() {
        return errorType;
    }

    public void setErrorType(String errorType) {
        this.errorType = errorType;
    }

    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

    public void setHttpStatusCode(Integer httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public ErrorLog(String errorLevel, String errorType, Integer httpStatusCode, String message,
            Date timestamp, String userIdentifier, String serviceName) {
        
        this.errorLevel = errorLevel;
        this.errorType = errorType;
        this.httpStatusCode = httpStatusCode;
        this.message = message;
        this.timestamp = timestamp;
        this.userIdentifier = userIdentifier;
        this.serviceName = serviceName;
    }

    public ErrorLog() {
    }

}

