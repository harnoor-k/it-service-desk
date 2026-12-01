package com.itservicedesk;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * HTTP entry point for the IT Service Desk application.
 */
public class WebServer {

    private static final Gson GSON = new Gson();
    private static final TicketManager TICKET_MANAGER = new TicketManager();
    private static final int MAX_REQUEST_BYTES = 16 * 1024;

    public static void main(String[] args) {
        int port = Integer.getInteger("server.port", 8080);

        try {
            HttpServer server = createServer(port);
            server.start();

            System.out.println("------------------------------------");
            System.out.println("IT SERVICE DESK SERVER STARTED");
            System.out.println("------------------------------------");
            System.out.println("Dashboard: http://localhost:" + server.getAddress().getPort());
            System.out.println("Tickets API: http://localhost:" + server.getAddress().getPort()
                    + "/api/tickets");
            System.out.println("Press Ctrl+C to stop the server.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("Could not start web server: " + e.getMessage());
        }
    }

    /**
     * Creates the HTTP server. A port of 0 asks the operating system to select
     * an available port, which is useful for integration tests.
     */
    public static HttpServer createServer(int port) throws IOException {
        DatabaseConnection.initializeDatabase();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendError(exchange, 405, "Method not allowed.");
                return;
            }

            JsonObject response = new JsonObject();
            response.addProperty("status", "running");
            response.addProperty("message", "IT Service Desk API is working");
            sendJson(exchange, 200, response);
        });

        server.createContext("/api/tickets", WebServer::handleTicketRequest);
        server.createContext("/", WebServer::serveStaticResource);

        return server;
    }

    private static void handleTicketRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("GET".equals(method) && "/api/tickets".equals(path)) {
                List<Ticket> tickets = TICKET_MANAGER.getAllTickets();
                sendJson(exchange, 200, tickets);
                return;
            }

            if ("POST".equals(method) && "/api/tickets".equals(path)) {
                createTicket(exchange);
                return;
            }

            if (path.startsWith("/api/tickets/")) {
                int id = extractTicketId(path);

                if (id <= 0) {
                    sendError(exchange, 400, "Invalid ticket ID.");
                    return;
                }

                if ("PUT".equals(method)) {
                    updateTicket(exchange, id);
                    return;
                }

                if ("DELETE".equals(method)) {
                    deleteTicket(exchange, id);
                    return;
                }
            }

            exchange.getResponseHeaders().set("Allow", "GET, POST, PUT, DELETE");
            sendError(exchange, 405, "Method not allowed.");

        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            System.err.println("API error: " + e.getMessage());
            sendError(exchange, 500, "An unexpected server error occurred.");
        }
    }

    private static void createTicket(HttpExchange exchange) throws IOException {
        JsonObject json = readJson(exchange);

        Ticket ticket = TICKET_MANAGER.createTicket(
                getJsonValue(json, "title"),
                getJsonValue(json, "description"),
                getJsonValue(json, "priority"),
                getJsonValue(json, "category"),
                getJsonValue(json, "assignedTechnician")
        );

        sendJson(exchange, 201, ticket);
    }

    private static void updateTicket(HttpExchange exchange, int id)
            throws IOException {

        JsonObject json = readJson(exchange);

        boolean updated = TICKET_MANAGER.updateTicket(
                id,
                getJsonValue(json, "status"),
                getJsonValue(json, "priority"),
                getJsonValue(json, "assignedTechnician")
        );

        if (!updated) {
            sendError(exchange, 404, "Ticket not found.");
            return;
        }

        JsonObject response = new JsonObject();
        response.addProperty("message", "Ticket updated successfully.");
        sendJson(exchange, 200, response);
    }

    private static void deleteTicket(HttpExchange exchange, int id)
            throws IOException {

        if (!TICKET_MANAGER.deleteTicket(id)) {
            sendError(exchange, 404, "Ticket not found.");
            return;
        }

        JsonObject response = new JsonObject();
        response.addProperty("message", "Ticket deleted successfully.");
        sendJson(exchange, 200, response);
    }

    private static JsonObject readJson(HttpExchange exchange)
            throws IOException {

        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        if (contentType == null
                || !contentType.toLowerCase().startsWith("application/json")) {
            throw new IllegalArgumentException(
                    "Content-Type must be application/json.");
        }

        byte[] body = exchange.getRequestBody().readNBytes(MAX_REQUEST_BYTES + 1);

        if (body.length == 0) {
            throw new IllegalArgumentException("Request body is required.");
        }

        if (body.length > MAX_REQUEST_BYTES) {
            throw new IllegalArgumentException("Request body is too large.");
        }

        try {
            JsonElement parsed = JsonParser.parseString(
                    new String(body, StandardCharsets.UTF_8));

            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException(
                        "Request body must be a JSON object.");
            }

            return parsed.getAsJsonObject();

        } catch (com.google.gson.JsonParseException e) {
            throw new IllegalArgumentException("Request body contains invalid JSON.");
        }
    }

    private static String getJsonValue(JsonObject json, String key) {
        JsonElement value = json.get(key);

        if (value == null || value.isJsonNull()) {
            return "";
        }

        if (!value.isJsonPrimitive()) {
            throw new IllegalArgumentException(
                    "Field '" + key + "' must contain a text value.");
        }

        return value.getAsString().trim();
    }

    private static int extractTicketId(String path) {
        String prefix = "/api/tickets/";

        if (!path.startsWith(prefix)) {
            return -1;
        }

        String idText = path.substring(prefix.length());

        if (idText.isBlank() || idText.contains("/")) {
            return -1;
        }

        try {
            return Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void serveStaticResource(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed.", "text/plain");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String resource;
        String contentType;

        switch (path) {
            case "/", "/index.html" -> {
                resource = "/static/index.html";
                contentType = "text/html";
            }
            case "/style.css" -> {
                resource = "/static/style.css";
                contentType = "text/css";
            }
            case "/script.js" -> {
                resource = "/static/script.js";
                contentType = "application/javascript";
            }
            default -> {
                sendText(exchange, 404, "Page not found.", "text/plain");
                return;
            }
        }

        try (InputStream input = WebServer.class.getResourceAsStream(resource)) {
            if (input == null) {
                sendText(exchange, 404, "File not found.", "text/plain");
                return;
            }

            sendBytes(exchange, 200, input.readAllBytes(), contentType);

        } catch (IOException e) {
            sendText(exchange, 500, "Could not load file.", "text/plain");
        }
    }

    private static void sendError(
            HttpExchange exchange, int statusCode, String message)
            throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message == null ? "Request failed." : message);
        sendJson(exchange, statusCode, error);
    }

    private static void sendJson(
            HttpExchange exchange, int statusCode, Object body)
            throws IOException {

        sendText(exchange, statusCode, GSON.toJson(body), "application/json");
    }

    private static void sendText(
            HttpExchange exchange,
            int statusCode,
            String body,
            String contentType) throws IOException {

        sendBytes(
                exchange,
                statusCode,
                body.getBytes(StandardCharsets.UTF_8),
                contentType
        );
    }

    private static void sendBytes(
            HttpExchange exchange,
            int statusCode,
            byte[] body,
            String contentType) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.getResponseHeaders().set("Referrer-Policy", "no-referrer");

        exchange.sendResponseHeaders(statusCode, body.length);

        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
