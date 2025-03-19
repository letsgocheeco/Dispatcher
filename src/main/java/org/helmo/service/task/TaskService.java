package org.helmo.service.task;

import org.helmo.service.ServiceProvider;
import org.helmo.service.task.strategy.DeleteTask;
import org.helmo.service.task.strategy.GetTask;
import org.helmo.service.task.strategy.PostTask;
import org.helmo.service.task.strategy.Task;
import org.helmo.thread.ContainerRunnable;

import java.util.*;

public class TaskService {
    public static final String TASK_POST_TYPE = "POST";
    public static final String TASK_DELETE_TYPE = "DELETE";
    public static final String TASK_GET_TYPE = "GET";

    private final List<Task> tasks = Collections.synchronizedList(new ArrayList<>());
    private final ServiceProvider serviceProvider;

    public TaskService(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public boolean addTask(String type, String username, List<String> args, String containerId){
        if (serviceProvider.getContainerService().getContainer(containerId) == null) return false;
        Task task = switch (type) {
            case TASK_POST_TYPE -> new PostTask(serviceProvider, username, containerId, args);
            case TASK_DELETE_TYPE -> new DeleteTask(serviceProvider, username, containerId, args);
            case TASK_GET_TYPE -> new GetTask(serviceProvider, username, containerId, args);
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
        tasks.add(task);
        return true;
    }

    public boolean addTask(String type, String username, List<String> args) {
       return this.addTask(type, username, args, serviceProvider.getContainerService().getCurrentContainerId());
    }

    public boolean executeTask(ContainerRunnable container) {
        for (var task : tasks){
            if (task.getContainerId().equals(container.getContainerId())){
                task.onExecute(container);
                return true;
            }
        }
        return false;
    }

    public void onReceiveResult(ContainerRunnable container, boolean isSuccess, List<String> args) {
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.getContainerId().equals(container.getContainerId())) {
                if (isSuccess) {
                    task.onSuccess(container, args);
                } else {
                    task.onError();
                }
                tasks.remove(i);
                return;
            }
        }
    }


    public void onReceiveResult(ContainerRunnable container, boolean isSuccess){
        onReceiveResult(container, isSuccess, List.of());
    }




}
