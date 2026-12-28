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
        System.out.pr
