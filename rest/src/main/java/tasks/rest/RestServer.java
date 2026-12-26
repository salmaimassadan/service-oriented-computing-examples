package tasks.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tasks.common.Task;
import tasks.common.TaskStore;

/** GET /api/tasks/{id} and POST /api/tasks. */
public class RestServer {
    private static final Pattern ONE_TASK = Pattern.compile("/api/tasks/(\\d{1,9})");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final TaskStore STORE = new TaskStore();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        server.createContext("/api/tasks", RestServer::handle);
        server.start();
        System.out.println("REST service: http://localhost:8080/api/tasks/42");
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        Matcher one = ONE_TASK.matcher(path);

        if (one.matches()) {
            if (!method.equals("GET")) {
                exchange.getResponseHeaders().set("Allow", "GET");
                send(exchange, 405, error("Method not allowed"));
                return;
            }
            var task = STORE.find(Integer.parseInt(one.group(1)));
            if (task.isPresent()) {
                send(exchange, 200, task.get());
            } else {
                send(exchange, 404, error("Task not found"));
            }
        } else if (path.equals("/api/tasks")) {
            if (!method.equals("POST")) {
                exchange.getResponseHeaders().set("Allow", "POST");
                send(exchange, 405, error("Method not allowed"));
                return;
            }
            create(exchange);
        } else {
            send(exchange, 404, error("Unknown resource"));
        }
    }

    private static void create(HttpExchange exchange) throws IOException {
        JsonNode body;
        try {
            body = JSON.readTree(exchange.getRequestBody().readAllBytes());
        } catch (JsonProcessingException e) {
            send(exchange, 400, error("Invalid JSON"));
            return;
        }
        if (!body.path("title").isTextual() || !body.path("owner").isTextual()) {
            send(exchange, 400, error("'title' and 'owner' are required"));
            return;
        }
        Task task = STORE.create(body.get("title").asText(),
                body.path("completed").asBoolean(false), body.get("owner").asText());
        exchange.getResponseHeaders().set("Location", "/api/tasks/" + task.id());
        send(exchange, 201, task);
    }

    private static Map<String, String> error(String message) {
        return Map.of("error", message);
    }

    private static void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
