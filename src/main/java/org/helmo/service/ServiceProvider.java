package org.helmo.service;

import org.helmo.protocol.Protocols;
import org.helmo.service.task.TaskService;

public class ServiceProvider {
    private final ConfigService configService;
    private final AuthService authService;
    private final FileService fileService;
    private final ContainerService containerService;
    private final ClientService clientService;
    private TaskService taskService;
    private Protocols protocols;

    public ServiceProvider(
            ConfigService configService, AuthService authService, FileService fileService,
            ContainerService containerService, ClientService clientService) {
        this.configService = configService;
        this.authService = authService;
        this.fileService = fileService;
        this.containerService = containerService;
        this.clientService = clientService;

    }

    public Protocols getProtocols() {
        return protocols;
    }

    public void setProtocols(Protocols protocols) {
        this.protocols = protocols;
    }

    public ConfigService getConfigService() {
        return configService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public FileService getFileService() {
        return fileService;
    }

    public ContainerService getContainerService() {
        return containerService;
    }

    public ClientService getClientService() {
        return clientService;
    }

    public TaskService getTaskService() {
        return taskService;
    }

    public void setTaskService(TaskService taskService) {
        this.taskService = taskService;
    }
}
