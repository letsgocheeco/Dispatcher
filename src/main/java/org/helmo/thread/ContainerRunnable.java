package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

    private boolean running = true;

    private PrintWriter printWriter;
    private OutputStream outputStream;
    private InputStream inputStream;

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
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             InputStream input = socket.getInputStream()) {
            outputStream = output;
            printWriter = writer;
            inputStream = input;
            logger.info("Connexion avec le container {}", containerId);
            while (running) {
                if (socket.isClosed() || !socket.isConnected()) {
                    this.end();
                } else {
                    this.executeTask(reader);
                }
            }
        } catch (IOException e) {
            logger.error("********Erreur de connexion avec le container*******");
            this.end();
        }
    }

    private void executeTask(BufferedReader reader) throws IOException {
        if (serviceProvider.getTaskService().executeTask(this)) {
            logger.info("Execution d'un tache par le container {}", containerId);
            String receivedMessage = reader.readLine();
            logger.info("Reponse du container {} : {}", containerId, receivedMessage);

            if (receivedMessage == null) {
                logger.info("Erreur de la réponse du container {}", containerId);
                this.end();
                return;
            }

            if (serviceProvider.getProtocols().executeProtocol(this, receivedMessage)) {
                logger.info("Protocol du container executé");
            } else {
                logger.info("Protocol du container non trouvé");
            }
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

    public String getContainerId() {
        return containerId;
    }

    public InputStream getInputStream() {
        return inputStream;
    }
}
