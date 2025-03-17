package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.protocol.Protocols;
import org.helmo.service.ClientService;

import javax.net.ssl.SSLSocket;
import java.io.*;
import java.util.Map;

public class ClientRunnable implements Runnable {

    private static final Logger logger = LogManager.getLogger(ClientRunnable.class);

    private final ClientService clientService;
    private final SSLSocket clientSocket;
    private final Protocols protocols;
    private PrintWriter printWriter;
    private InputStream inputStream;

    private String username = null;
    private boolean running;
    private OutputStream outputStream;

    public ClientRunnable(ClientService clientService, SSLSocket clientSocket, Protocols protocols) {
        this.clientService = clientService;
        this.clientSocket = clientSocket;
        this.protocols = protocols;
    }

    @Override
    public void run() {
        running = true;
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);
                InputStream input = clientSocket.getInputStream();
                OutputStream output = clientSocket.getOutputStream();
        ) {
            printWriter = writer;
            inputStream = input;
            outputStream = output;
            while (running) {
                String receivedMessage = reader.readLine();
                if (receivedMessage == null) {
                    this.end();
                } else {
                    logger.info("Message reçu du client {}: {}", username == null ? "anonyme" : username, receivedMessage);
                    if (protocols.executeProtocol(this, receivedMessage)) {
                        logger.info("Protocol executé");
                    } else {
                        logger.info("Protocol non trouvé");
                    }
                }
            }
        } catch (IOException ex) {
            logger.error("********Erreur de connexion avec le client*******");
        }
    }


    public boolean isAuth() {
        return username != null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void sendProtocol(String protocol) {
        printWriter.println(protocol);
    }

    public void sendProtocol(String template, Map<String, String> values) {
        sendProtocol(protocols.buildProtocol(template, values));
    }

    public void end() {
        running = false;
        try {
            clientSocket.close();
        } catch (IOException e) {
            logger.error("Erreur lors de la fermeture du socket du client", e);
        }
        logger.info("Connexion fermée avec le client {}", this.getUsername() == null ? "anonyme" : this.getUsername());
        clientService.remove(this);
    }


    public InputStream getInputStream() {
        return inputStream;
    }

    public OutputStream getOutputStream() {
        return outputStream;
    }
}
