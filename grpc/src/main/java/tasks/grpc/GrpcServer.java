package tasks.grpc;

import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import tasks.common.TaskStore;
import tasks.grpc.generated.CreateTaskRequest;
import tasks.grpc.generated.GetTaskRequest;
import tasks.grpc.generated.Task;
import tasks.grpc.generated.TaskServiceGrpc;

public class GrpcServer {
    public static void main(String[] args) throws IOException, InterruptedException {
        var server = ServerBuilder.forPort(50051).addService(new Service()).build().start();
        System.out.println("gRPC service: localhost:50051");
        server.awaitTermination();
    }

    static class Service extends TaskServiceGrpc.TaskServiceImplBase {
        private final TaskStore store = new TaskStore();

        @Override
        public void getTask(GetTaskRequest request, StreamObserver<Task> response) {
            var task = store.find(request.getId());
            if (task.isEmpty()) {
                response.onError(Status.NOT_FOUND
                        .withDescription("Task " + request.getId() + " not found")
                        .asRuntimeException());
                return;
            }
            reply(response, task.get());
        }

        @Override
        public void createTask(CreateTaskRequest request, StreamObserver<Task> response) {
            reply(response, store.create(request.getTitle(), request.getCompleted(), request.getOwner()));
        }

        private void reply(StreamObserver<Task> response, tasks.common.Task task) {
            response.onNext(Task.newBuilder()
                    .setId(task.id())
                    .setTitle(task.title())
                    .setCompleted(task.completed())
                    .setOwner(task.owner())
                    .build());
            response.onCompleted();
        }
    }
}
