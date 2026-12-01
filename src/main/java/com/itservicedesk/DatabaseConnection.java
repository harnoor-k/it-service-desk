package com.itservicedesk;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistence for support tickets using SQLite.
 *
 * The database path can be overridden with the
 * "service.desk.database" system property. This is useful for isolated tests.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_DATABASE = "service_desk.db";

    private DatabaseConnection() {
        // Utility class
    }

    private static String getDatabaseUrl() {
        String databasePath = System.getProperty(
                "service.desk.database", DEFAULT_DATABASE);
        return "jdbc:sqlite:" + databasePath;
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(getDatabaseUrl());
    }

    public static void initializeDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS tickets (
                    id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    priority TEXT NOT NULL,
                    status TEXT NOT NULL,
                    category TEXT NOT NULL,
                    assigned_technician TEXT NOT NULL
                )
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not initialize the ticket database.", e);
        }
    }

    /**
     * Inserts a ticket and lets SQLite generate its ID.
     * Existing databases remain compatible because id is INTEGER PRIMARY KEY.
     */
    public static Ticket createTicket(
            String title,
            String description,
            String priority,
            String status,
            String category,
            String technician) {

        String sql = """
                INSERT INTO tickets
                    (title, description, priority, status, category, assigned_technician)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, title);
            statement.setString(2, description);
            statement.setString(3, priority);
            statement.setString(4, status);
            statement.setString(5, category);
            statement.setString(6, technician);
            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (!result.next()) {
                    throw new SQLException("SQLite did not return a generated ticket ID.");
                }

                int id = result.getInt(1);
                return new Ticket(
                        id, title, description, priority, status, category, technician);
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not create ticket.", e);
        }
    }

    /**
     * Saves a ticket with an explicitly supplied ID.
     * Primarily useful for importing records and tests.
     */
    public static boolean saveTicket(Ticket ticket) {
        String sql = """
                INSERT OR IGNORE INTO tickets
                    (id, title, description, priority, status, category, assigned_technician)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ticket.getId());
            statement.setString(2, ticket.getTitle());
            statement.setString(3, ticket.getDescription());
            statement.setString(4, ticket.getPriority());
            statement.setString(5, ticket.getStatus());
            statement.setString(6, ticket.getCategory());
            statement.setString(7, ticket.getAssignedTechnician());

            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save ticket.", e);
        }
    }

    public static List<Ticket> getAllTickets() {
        String sql = "SELECT * FROM tickets ORDER BY id";
        List<Ticket> tickets = new ArrayList<>();

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                tickets.add(mapTicket(result));
            }
            return tickets;

        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve tickets.", e);
        }
    }

    public static Ticket getTicketById(int id) {
        String sql = "SELECT * FROM tickets WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapTicket(result) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve ticket.", e);
        }
    }

    /**
     * Updates all editable fields atomically. Either all fields are saved,
     * or the transaction is rolled back.
     */
    public static boolean updateTicket(
            int id, String status, String priority, String technician) {

        String sql = """
                UPDATE tickets
                SET status = ?, priority = ?, assigned_technician = ?
                WHERE id = ?
                """;

        try (Connection connection = connect()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, status);
                statement.setString(2, priority);
                statement.setString(3, technician);
                statement.setInt(4, id);

                int updatedRows = statement.executeUpdate();
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not update ticket.", e);
        }
    }

    public static boolean updateTicketStatus(int id, String status) {
        return updateSingleField(
                "UPDATE tickets SET status = ? WHERE id = ?", status, id);
    }

    public static boolean updateTicketPriority(int id, String priority) {
        return updateSingleField(
                "UPDATE tickets SET priority = ? WHERE id = ?", priority, id);
    }

    public static boolean assignTechnician(int id, String technician) {
        return updateSingleField(
                "UPDATE tickets SET assigned_technician = ? WHERE id = ?",
                technician, id);
    }

    private static boolean updateSingleField(String sql, String value, int id) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update ticket.", e);
        }
    }

    public static boolean deleteTicket(int id) {
        String sql = "DELETE FROM tickets WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete ticket.", e);
        }
    }

    private static Ticket mapTicket(ResultSet result) throws SQLException {
        return new Ticket(
                result.getInt("id"),
                result.getString("title"),
                result.getString("description"),
                result.getString("priority"),
                result.getString("status"),
                result.getString("category"),
                result.getString("assigned_technician")
        );
    }
}
