package tasks.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.util.concurrent.TimeUnit;
import tasks.grpc.generated.CreateTaskRequest;
import tasks.grpc.generated.GetTaskRequest;
import tasks.grpc.generated.Task;
import tasks.grpc.generated.TaskServiceGrpc;

public class GrpcClient {
    public static void main(String[] args) throws InterruptedException {
        // Plaintext is for local demonstration only; use TLS in production.
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 50051)
                .usePlaintext()
                .build();
        try {
            var stub = TaskServiceGrpc.newBlockingStub(channel);
            Task task = stub.getTask(GetTaskRequest.newBuilder().setId(42).build());
            System.out.println(task);

            Task created = stub.createTask(CreateTaskRequest.newBuilder()
                    .setTitle("Review gRPC example")
                    .setOwner("Meron")
                    .build());
            System.out.println(created);
        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
