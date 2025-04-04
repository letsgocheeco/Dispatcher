package org.helmo.service.task;

import org.helmo.service.ServiceProvider;
import org.helmo.service.task.strategy.DeleteTask;
import org.helmo.service.task.strategy.GetTask;
import org.helmo.service.task.strategy.PostTask;
import org.helmo.service.task.strategy.Task;
import org.helmo.thread.ContainerRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TaskService {
    public static final String TASK_POST_TYPE = "POST";
    public static final String TASK_DELETE_TYPE = "DELETE";
    public static final String TASK_GET_TYPE = "GET";

    private final Queue<Task> tasks = new ConcurrentLinkedQueue<>();
    private final ServiceProvider serviceProvider;

    public TaskService(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public synchronized boolean addTask(String type, String username, List<String> args, String containerId) {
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
        return this.addTask(type, username, args, this.getContainerIdWithLeastTasks());
    }

    public boolean executeTask(ContainerRunnable container) {
        for (var task : tasks) {
            if (task.getContainerId().equals(container.getContainerId())) {
                task.onExecute(container);
                return true;
            }
        }
        return false;
    }

    public void onReceiveResult(ContainerRunnable container, boolean isSuccess, List<String> args) {
        Task toRemove = null;

        for (Task task : tasks) {
            if (task.getContainerId().equals(container.getContainerId())) {
                if (isSuccess) {
                    task.onSuccess(container, args);
                } else {
                    task.onError();
                }
                toRemove = task;
                break;
            }
        }

        if (toRemove != null) {
            tasks.remove(toRemove);
        }
    }


    public void onReceiveResult(ContainerRunnable container, boolean isSuccess) {
        onReceiveResult(container, isSuccess, List.of());
    }


    public String getContainerIdWithLeastTasks() {
        var containerIds = serviceProvider.getContainerService().getAllContainerIds();
        if (containerIds.isEmpty()) return null;

        Map<String, Integer> taskCountMap = new HashMap<>();
        for (Task task : tasks) {
            String id = task.getContainerId();
            taskCountMap.put(id, taskCountMap.getOrDefault(id, 0) + 1);
        }
        String bestId = null;
        int min = Integer.MAX_VALUE;
        for (String id : containerIds) {
            int count = taskCountMap.getOrDefault(id, 0);
            if (count < min) {
                min = count;
                bestId = id;
            }
        }
        return bestId;
    }


}
