package org.helmo.net;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.security.SSLConnexion;
import org.helmo.security.SSLConnexionImpl;
import org.helmo.service.ClientService;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class TcpServer {

    private static final Logger logger = LogManager.getLogger(TcpServer.class);

    private final int port;
    private final ClientService clientService;
    private boolean running = true;

    public TcpServer(int port, ClientService clientService) {
        this.port = port;
        this.clientService = clientService;
    }

    /**
     * Démarre le serveur SSL/TLS (tourne sur le thread principal)
     */
    public void start() {
        try (SSLConnexion sslConnexion = new SSLConnexionImpl(port);
             SSLServerSocket sslServerSocket = sslConnexion.getSSLServerSocket()) {
            logger.info("Serveur SSL/TLS démarré sur le port {}", port);
            while (running) {
                SSLSocket clientSocket = (SSLSocket) sslServerSocket.accept();
                logger.info("Client connecté : {}", clientSocket.getInetAddress());
                clientService.startClient(clientSocket);
            }
        } catch (IOException | GeneralSecurityException e) {
            logger.error("********Erreur de lancement du serveur*******", e);
        }
    }

    public void end() {
        running = false;
    }
}
