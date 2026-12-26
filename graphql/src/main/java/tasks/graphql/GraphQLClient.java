package tasks.graphql;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class GraphQLClient {
    public static void main(String[] args) throws IOException, InterruptedException {
        // Only the selected fields are returned.
        send("""
                query { task(id: "42") { title completed } }
                """);
        send("""
                mutation { createTask(title: "Review gRPC example", owner: "Salma") { id title } }
                """);
    }

    private static void send(String query) throws IOException, InterruptedException {
        String body = new ObjectMapper().writeValueAsString(Map.of("query", query));
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:8082/graphql"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println(response.body());
    }
}
