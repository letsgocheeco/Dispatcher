package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.protocol.Protocols;
import org.helmo.service.ContainerService;
import org.helmo.service.ServiceProvider;

import java.io.*;
import java.net.Socket;
import java.util.Map;

public class ContainerRunnable implements Runnable {
    private static final Logger logger = LogManager.getLogger(ContainerRunnable.class);

    private final String containerId;
    private final String ip;
    private final int port;
    private final ServiceProvider serviceProvider;

    private boolean running;

    private PrintWriter printWriter;
    private OutputStream outputStream;

    public ContainerRunnable(String containerId, String ip, int port, ServiceProvider serviceProvider) {
        this.containerId = containerId;
        this.ip = ip;
        this.port = port;
        this.serviceProvider = serviceProvider;
    }

    @Override
    public void run() {
        try (Socket socket = new Socket(ip, port);
             OutputStream output = socket.getOutputStream();
             PrintWriter writer = new PrintWriter(output, true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));) {
            outputStream = output;
            printWriter = writer;
            while (running){
                if(serviceProvider.getTaskService().executeTask(this)){
                    String receivedMessage = reader.readLine();
                    serviceProvider.getProtocols().executeProtocol(this, receivedMessage);
                }
            }
        } catch (IOException e) {
            logger.error("********Erreur de connexion avec le container*******");
        }
    }

    public void end() {
        running = false;
        logger.info("Connexion fermée avec le container {}", this.containerId);
        serviceProvider.getContainerService().remove(this.containerId);
    }

    public OutputStream getOutputStream() {
        return outputStream;
    }

    public void sendProtocol(String template) {
        printWriter.println(template);
    }
    public void sendProtocol(String template, Map<String, String> values) {
        printWriter.println(serviceProvider.getProtocols().buildProtocol(template, values));
    }

    public String getContainerId(){
        return containerId;
    }

}
