package tasks.soap;

import jakarta.jws.WebService;
import tasks.common.TaskStore;
import tasks.soap.generated.CreateTaskRequest;
import tasks.soap.generated.GetTaskRequest;
import tasks.soap.generated.Task;
import tasks.soap.generated.TaskNotFoundMessage;
import tasks.soap.generated.TaskPortType;

/** Implements the interface generated from tasks.wsdl (contract-first). */
@WebService(endpointInterface = "tasks.soap.generated.TaskPortType",
        targetNamespace = "http://example.org/tasks",
        serviceName = "TaskService", portName = "TaskPort")
public class TaskSoapService implements TaskPortType {
    private final TaskStore store = new TaskStore();

    @Override
    public Task getTask(GetTaskRequest request) throws TaskNotFoundMessage {
        String message = "Task " + request.getTaskId() + " not found";
        return store.find(request.getTaskId())
                .map(TaskSoapService::toXml)
                .orElseThrow(() -> new TaskNotFoundMessage(message, message));
    }

    @Override
    public Task createTask(CreateTaskRequest request) {
        return toXml(store.create(request.getTitle(), request.isCompleted(), request.getOwner()));
    }

    private static Task toXml(tasks.common.Task task) {
        Task xml = new Task();
        xml.setId(task.id());
        xml.setTitle(task.title());
        xml.setCompleted(task.completed());
        xml.setOwner(task.owner());
        return xml;
    }
}
