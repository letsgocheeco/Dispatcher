package org.helmo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.model.Config;
import org.helmo.net.TcpServer;
import org.helmo.protocol.Protocols;
import org.helmo.service.*;
import org.helmo.service.task.TaskService;
import org.helmo.thread.UdpListenerRunnable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;


public class Program {

    public static final String RESSOURCES_PATH = "src/main/resources/";
    private static final Logger logger = LogManager.getLogger(Program.class);


    public static void main(String[] args) throws IOException {
        ConfigService configService = new ConfigService();
        Config config = configService.getConfig();
        AuthService authService = new AuthService(configService);
        FileService fileService = new FileService(config.getWorkingFolderPath());
        ContainerService containerService = new ContainerService();
        ClientService clientService = new ClientService();
        ServiceProvider serviceProvider = new ServiceProvider(configService, authService, fileService, containerService, clientService);
        TaskService taskService = new TaskService(serviceProvider);
        Protocols protocols = new Protocols(serviceProvider);
        serviceProvider.setTaskService(taskService);
        serviceProvider.setProtocols(protocols);
        containerService.setServiceProvider(serviceProvider);
        clientService.setProtocols(protocols);

        UdpListenerRunnable listener = new UdpListenerRunnable(config.getMulticastAddress(), config.getMulticastPort(), config.getNetworkInterface(), protocols);
        Thread listenerThread = new Thread(listener);
        listenerThread.start();
        
        TcpServer tcpServer = new TcpServer(config.getUnicastPort(), clientService);
        tcpServer.start();
    }

    
}
