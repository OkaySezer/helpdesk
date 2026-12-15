package edu.mcbu.helpdesk.ticket;

import java.time.LocalDateTime;

/**
 * A help-desk ticket (core domain object, unit-testable without Spring).
 */
public class Ticket {

    private Long id;
    private final String title;
    private final String description;
    private TicketStatus status;
    private final LocalDateTime createdAt;
    private TicketCategory category;
    private TicketPriority priority;
    private String requester;
    private String assignee;
    private String resolutionNote;

    public Ticket(String title, String description, TicketStatus status, LocalDateTime createdAt) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    /**
     * Move this ticket to {@code target} if the lifecycle allows it.
     *
     * @throws InvalidTransitionException if the move is not allowed from the current status
     */
    public void transitionTo(TicketStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidTransitionException(status, target);
        }
        this.status = target;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    /** Username of the person who opened the ticket. */
    public String getRequester() {
        return requester;
    }

    public void setRequester(String requester) {
        this.requester = requester;
    }

    /** Username of the technician the ticket is assigned to, or null. */
    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    /** Why and how the ticket was resolved; null until it is resolved. */
    public String getResolutionNote() {
        return resolutionNote;
    }
}
