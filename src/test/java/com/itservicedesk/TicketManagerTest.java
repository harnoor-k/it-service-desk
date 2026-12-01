package com.itservicedesk;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketManagerTest {

    private static final int TEST_TICKET_ID = 987654321;

    @TempDir
    static Path temporaryDirectory;

    private static String previousDatabaseProperty;

    private TicketManager ticketManager;

    @BeforeAll
    static void configureTestDatabase() {
        previousDatabaseProperty = System.getProperty("service.desk.database");
        System.setProperty(
                "service.desk.database",
                temporaryDirectory.resolve("ticket-manager-test.db").toString());

        DatabaseConnection.initializeDatabase();
    }

    @AfterAll
    static void restoreDatabaseProperty() {
        if (previousDatabaseProperty == null) {
            System.clearProperty("service.desk.database");
        } else {
            System.setProperty("service.desk.database", previousDatabaseProperty);
        }
    }

    @BeforeEach
    void setUp() {
        ticketManager = new TicketManager();
        DatabaseConnection.deleteTicket(TEST_TICKET_ID);

        Ticket testTicket = new Ticket(
                TEST_TICKET_ID,
                "Automated Test Ticket",
                "This ticket is used for automated testing",
                "High",
                "Open",
                "Network",
                "Unassigned");

        assertTrue(DatabaseConnection.saveTicket(testTicket));
    }

    @AfterEach
    void cleanUp() {
        DatabaseConnection.deleteTicket(TEST_TICKET_ID);
    }

    @Test
    void shouldFindExistingTicket() {
        Ticket foundTicket = ticketManager.findTicketById(TEST_TICKET_ID);

        assertNotNull(foundTicket);
        assertEquals("Automated Test Ticket", foundTicket.getTitle());
    }

    @Test
    void shouldReturnNullWhenTicketDoesNotExist() {
        assertNull(ticketManager.findTicketById(999999999));
    }

    @Test
    void shouldReturnNullForInvalidTicketId() {
        assertNull(ticketManager.findTicketById(-1));
        assertNull(ticketManager.findTicketById(0));
    }

    @Test
    void shouldRetrieveAllTickets() {
        List<Ticket> tickets = ticketManager.getAllTickets();

        assertTrue(tickets.stream()
                .anyMatch(ticket -> ticket.getId() == TEST_TICKET_ID));
    }

    @Test
    void shouldCreateTicketWithDatabaseGeneratedId() {
        Ticket created = ticketManager.createTicket(
                "New test request",
                "A test request created through the service",
                "medium",
                "Software",
                "");

        assertTrue(created.getId() > 0);
        assertEquals("Medium", created.getPriority());
        assertEquals("Open", created.getStatus());
        assertEquals("Unassigned", created.getAssignedTechnician());

        Ticket persisted = ticketManager.findTicketById(created.getId());
        assertNotNull(persisted);
        assertEquals("New test request", persisted.getTitle());

        assertTrue(ticketManager.deleteTicket(created.getId()));
    }

    @Test
    void shouldRejectBlankTicketTitle() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.createTicket(
                        " ", "Description", "High", "Software", ""));
    }

    @Test
    void shouldRejectInvalidPriorityWhenCreatingTicket() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.createTicket(
                        "Title", "Description", "Urgent", "Software", ""));
    }

    @Test
    void shouldRejectInvalidTicketStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.updateTicket(
                        TEST_TICKET_ID, "Invalid Status", "High", "Alex"));
    }

    @Test
    void shouldRejectNullTicketStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.updateTicket(
                        TEST_TICKET_ID, null, "High", "Alex"));
    }

    @Test
    void shouldRejectInvalidTicketPriority() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.updateTicket(
                        TEST_TICKET_ID, "Open", "Urgent", "Alex"));
    }

    @Test
    void shouldRejectNullTicketPriority() {
        assertThrows(IllegalArgumentException.class, () ->
                ticketManager.updateTicket(
                        TEST_TICKET_ID, "Open", null, "Alex"));
    }

    @Test
    void shouldRejectUpdatingNonexistentTicket() {
        assertFalse(ticketManager.updateTicket(
                999999999, "Open", "High", "Alex Johnson"));
    }

    @Test
    void shouldUseDefaultTechnicianWhenNameIsBlank() {
        assertTrue(ticketManager.updateTicket(
                TEST_TICKET_ID, "In Progress", "High", "   "));

        Ticket updated = ticketManager.findTicketById(TEST_TICKET_ID);
        assertEquals("Unassigned", updated.getAssignedTechnician());
    }

    @Test
    void shouldUpdateAllTicketFieldsInOneOperation() {
        boolean result = ticketManager.updateTicket(
                TEST_TICKET_ID,
                "in progress",
                "critical",
                "Alex Johnson");

        assertTrue(result);

        Ticket updatedTicket = ticketManager.findTicketById(TEST_TICKET_ID);
        assertNotNull(updatedTicket);
        assertEquals("In Progress", updatedTicket.getStatus());
        assertEquals("Critical", updatedTicket.getPriority());
        assertEquals("Alex Johnson", updatedTicket.getAssignedTechnician());
    }

    @Test
    void shouldDeleteExistingTicket() {
        assertTrue(ticketManager.deleteTicket(TEST_TICKET_ID));
        assertNull(ticketManager.findTicketById(TEST_TICKET_ID));
    }

    @Test
    void shouldRejectDeletingNonexistentTicket() {
        assertFalse(ticketManager.deleteTicket(999999999));
    }
}
