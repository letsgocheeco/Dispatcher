package org.helmo.service;

import org.helmo.protocol.Protocols;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.*;

public class ContainerService {
    private final Map<String, ContainerRunnable> containers = Collections.synchronizedMap(new HashMap<>());
    private int index = 0;
    private ServiceProvider serviceProvider;


    public void startContainer(String containerId, String ip, int port) {
        ContainerRunnable container = containers.get(containerId);
        if (container == null){
            ContainerRunnable containerRunnable = new ContainerRunnable(containerId, ip, port, serviceProvider);
            Thread containerThread = new Thread(containerRunnable);
            containers.put(containerId, containerRunnable);
            containerThread.start();
        }
    }

    public void remove(String containerId) {
        containers.remove(containerId);
    }

    public ContainerRunnable getContainer(String containerId){
       return containers.get(containerId);
    }

    public synchronized String getCurrentContainerId(){
        if (containers.isEmpty()) {
            return null;
        }
        List<String> containerIds = new ArrayList<>(containers.keySet());
        index = index % containerIds.size();
        String containerId = containerIds.get(index);
        index = (index + 1) % containerIds.size();
        return containerId;
    }
    public void setServiceProvider(ServiceProvider serviceProvider){
        this.serviceProvider = serviceProvider;
    }
}
