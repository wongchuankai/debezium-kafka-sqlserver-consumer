package com.example.cdcconsumer.entities;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name="processed_events")
public class ProcessedEvent {

    @Id
    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(name = "source_db")
    private String sourceDb;

    @Column(name = "source_table")
    private String sourceTable;

    @Column(name = "commit_lsn")
    private String commitLsn;

    @Column(name = "operation")
    private String operation;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "retry_count")
    private int retryCount;

    @Column(name = "fully_processed")
    private Boolean fullyProcessed ;

    public ProcessedEvent() {}

    public ProcessedEvent(String eventId, String sourceDb, String sourceTable, String commitLsn, String operation, LocalDateTime processedAt, int retryCount, Boolean fullyProcessed) {
        this.eventId = eventId;
        this.sourceDb = sourceDb;
        this.sourceTable = sourceTable;
        this.commitLsn = commitLsn;
        this.operation = operation;
        this.processedAt = processedAt;
        this.retryCount = retryCount;
        this.fullyProcessed = fullyProcessed;
    }

    // getters and setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getSourceDb() {
        return sourceDb;
    }

    public void setSourceDb(String sourceDb) {
        this.sourceDb = sourceDb;
    }

    public String getSourceTable() {
        return sourceTable;
    }

    public void setSourceTable(String sourceTable) {
        this.sourceTable = sourceTable;
    }

    public String getCommitLsn() {
        return commitLsn;
    }

    public void setCommitLsn(String commitLsn) {
        this.commitLsn = commitLsn;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public Boolean isFullyProcessed() {
        return fullyProcessed;
    }

    public void setFullyProcessed(Boolean fullyProcessed) {
        this.fullyProcessed = fullyProcessed;
    }

}