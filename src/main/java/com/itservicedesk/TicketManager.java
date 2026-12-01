package com.itservicedesk;

import java.util.List;

/**
 * Application service containing ticket business rules.
 * The web layer calls this class instead of accessing SQLite directly.
 */
public class TicketManager {

    public static final String DEFAULT_TECHNICIAN = "Unassigned";

    public List<Ticket> getAllTickets() {
        return DatabaseConnection.getAllTickets();
    }

    public Ticket findTicketById(int id) {
        if (id <= 0) {
            return null;
        }
        return DatabaseConnection.getTicketById(id);
    }

    public Ticket createTicket(
            String title,
            String description,
            String priority,
            String category,
            String technician) {

        String cleanTitle = requireText(title, "Title", 150);
        String cleanDescription = requireText(description, "Description", 4000);
        String cleanCategory = requireText(category, "Category", 80);
        String cleanPriority = normalizePriority(priority);
        String cleanTechnician = technician == null || technician.isBlank()
                ? DEFAULT_TECHNICIAN
                : requireText(technician, "Technician", 100);

        return DatabaseConnection.createTicket(
                cleanTitle,
                cleanDescription,
                cleanPriority,
                "Open",
                cleanCategory,
                cleanTechnician
        );
    }

    public boolean updateTicket(
            int id,
            String status,
            String priority,
            String technician) {

        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }

        String cleanStatus = normalizeStatus(status);
        String cleanPriority = normalizePriority(priority);
        String cleanTechnician = technician == null || technician.isBlank()
                ? DEFAULT_TECHNICIAN
                : requireText(technician, "Technician", 100);

        return DatabaseConnection.updateTicket(
                id, cleanStatus, cleanPriority, cleanTechnician);
    }

    public boolean deleteTicket(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID must be positive.");
        }
        return DatabaseConnection.deleteTicket(id);
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }

        return switch (status.trim().toLowerCase()) {
            case "open" -> "Open";
            case "in progress" -> "In Progress";
            case "resolved" -> "Resolved";
            case "closed" -> "Closed";
            default -> throw new IllegalArgumentException("Invalid ticket status.");
        };
    }

    private String normalizePriority(String priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        return switch (priority.trim().toLowerCase()) {
            case "low" -> "Low";
            case "medium" -> "Medium";
            case "high" -> "High";
            case "critical" -> "Critical";
            default -> throw new IllegalArgumentException("Invalid ticket priority.");
        };
    }

    private String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }

        String cleaned = value.trim();
        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException(
                    field + " must be " + maxLength + " characters or fewer.");
        }
        return cleaned;
    }
}
