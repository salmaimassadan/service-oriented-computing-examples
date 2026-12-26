package tasks.soap;

import tasks.soap.generated.CreateTaskRequest;
import tasks.soap.generated.GetTaskRequest;
import tasks.soap.generated.Task;
import tasks.soap.generated.TaskNotFoundMessage;
import tasks.soap.generated.TaskPortType;
import tasks.soap.generated.TaskService;

public class SoapClient {
    public static void main(String[] args) throws TaskNotFoundMessage {
        TaskPortType port = new TaskService().getTaskPort();

        GetTaskRequest get = new GetTaskRequest();
        get.setTaskId(42);
        print(port.getTask(get));

        CreateTaskRequest create = new CreateTaskRequest();
        create.setTitle("Review gRPC example");
        create.setCompleted(false);
        create.setOwner("Meron");
        print(port.createTask(create));
    }

    private static void print(Task t) {
        System.out.printf("#%d %s (completed=%b, owner=%s)%n",
                t.getId(), t.getTitle(), t.isCompleted(), t.getOwner());
    }
}
