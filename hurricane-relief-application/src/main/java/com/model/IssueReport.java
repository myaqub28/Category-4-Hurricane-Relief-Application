package com.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Stores an issue submitted about a volunteers assignment
 * 
 * @author Muhammad Yaqub
 */
public class IssueReport {

    private final UUID reportId;
    private final UUID assignmentId;
    private final UUID reporterUserId;
    private final IssueType issueType;
    private final String description;
    private final LocalDateTime createdAt;

    /**
     * Creates a report or restores one from storage.
     */
    public IssueReport(UUID reportId, UUID assignmentId,
            UUID reporterUserId, IssueType issueType,
            String description, LocalDateTime createdAt) {
        this.reportId = Objects.requireNonNull(reportId);
        this.assignmentId = Objects.requireNonNull(assignmentId);
        this.reporterUserId = Objects.requireNonNull(reporterUserId);
        this.issueType = Objects.requireNonNull(issueType);
        this.createdAt = Objects.requireNonNull(createdAt);

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "A report description is required.");
        }

        this.description = description.trim();
    }

    public UUID getReportId() {
        return reportId;
    }

    public UUID getAssignmentId() {
        return assignmentId;
    }

    public UUID getReporterUserId() {
        return reporterUserId;
    }

    public IssueType getIssueType() {
        return issueType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}