# Service-Oriented Computing Examples

One task-management service (retrieve and create a task) implemented in Java with
SOAP/WSDL, REST, GraphQL and gRPC. CSC 7017, Télécom SudParis, 2026–2027.

Authors: Salma Imassadan, Meron Temesgen Welu

## Requirements
JDK 17+ and Maven 3.8+. The first build needs Internet access.

## Build
```bash
mvn clean install
```

## Run
Start a server in one terminal, then its client in a second one.

| Module | Port | Server class | Client class |
|---|---|---|---|
| soap | 8081 | tasks.soap.SoapServer | tasks.soap.SoapClient |
| rest | 8080 | tasks.rest.RestServer | tasks.rest.RestClient |
| graphql | 8082 | tasks.graphql.GraphQLServer | tasks.graphql.GraphQLClient |
| grpc | 50051 | tasks.grpc.GrpcServer | tasks.grpc.GrpcClient |

```bash
mvn -pl rest exec:java -Dexec.mainClass=tasks.rest.RestServer   # terminal 1
mvn -pl rest exec:java -Dexec.mainClass=tasks.rest.RestClient   # terminal 2
```

To run all four in turn: `bash scripts/smoke-test.sh`

## Layout
- `common/`: task model and in-memory store
- `soap/`: WSDL contract (`src/main/resources/wsdl/tasks.wsdl`), server, client
- `rest/`: server and client
- `graphql/`: schema (`src/main/resources/schema.graphqls`), server, client
- `grpc/`: contract (`src/main/proto/task.proto`), server, client
- `samples/`: illustrative messages

Educational code: no authentication or TLS, and data is lost on restart.
