package tasks.graphql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import graphql.ExecutionInput;
import graphql.GraphQL;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import tasks.common.TaskStore;

/** A single endpoint, POST /graphql, backed by schema.graphqls and two resolvers. */
public class GraphQLServer {
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        GraphQL graphQL = build(new TaskStore());
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8082), 0);
        server.createContext("/graphql", exchange -> handle(exchange, graphQL));
        server.start();
        System.out.println("GraphQL service: http://localhost:8082/graphql");
    }

    private static GraphQL build(TaskStore store) throws IOException {
        try (var schema = new InputStreamReader(
                GraphQLServer.class.getResourceAsStream("/schema.graphqls"), StandardCharsets.UTF_8)) {
            RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                    .type("Query", type -> type.dataFetcher("task", env ->
                            store.find(Integer.parseInt(env.getArgument("id"))).orElse(null)))
                    .type("Mutation", type -> type.dataFetcher("createTask", env ->
                            store.create(env.getArgument("title"),
                                    Boolean.TRUE.equals(env.getArgument("completed")),
                                    env.getArgument("owner"))))
                    .build();
            return GraphQL.newGraphQL(new SchemaGenerator()
                    .makeExecutableSchema(new SchemaParser().parse(schema), wiring)).build();
        }
    }

    private static void handle(HttpExchange exchange, GraphQL graphQL) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }
        int status = 200;
        Object result;
        try {
            var body = JSON.readTree(exchange.getRequestBody().readAllBytes());
            result = graphQL.execute(ExecutionInput.newExecutionInput()
                    .query(body.path("query").asText())
                    .build()).toSpecification();
        } catch (IOException e) {
            status = 400;
            result = Map.of("errors", "Invalid JSON request");
        }
        byte[] bytes = JSON.writeValueAsBytes(result);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
