package org.helmo.service.task.strategy;

import org.helmo.service.ServiceProvider;
import org.helmo.thread.ContainerRunnable;

import java.util.List;

public abstract class Task {

    protected final ServiceProvider serviceProvider;
    protected final String username;
    protected final String containerId;
    protected final List<String> args;

    public Task(ServiceProvider serviceProvider, String username, String containerId, List<String> args){
        this.serviceProvider = serviceProvider;
        this.username = username;
        this.containerId = containerId;
        this.args = args;
    }

    public String getContainerId() {
        return containerId;
    }

    public abstract void onExecute(ContainerRunnable containerRunnable);
    public abstract void onSuccess(ContainerRunnable containerRunnable, List<String> args);
    public abstract void onError();

    public String getUsername(){
        return username;
    }
}
