package org.helmo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.net.Server;
import org.helmo.security.SSLConnexion;
import org.helmo.security.SSLConnexionImpl;
import org.helmo.thread.ClientRunnable;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;


public class Program {

    public static final int DEFAULT_PORT = 32000;
    private static final Logger logger = LogManager.getLogger(Program.class);

    public static void main(String[] args) {
        System.setProperty("javax.net.debug", "ssl,handshake");
        SSLConnexion sslConnexion = new SSLConnexionImpl(DEFAULT_PORT);
        try (SSLServerSocket serverSocket = sslConnexion.getSSLServerSocket()) {
            System.out.println("Serveur en attente de connexions...");
            Server server = new Server();
            ExecutorService pool = server.getPool();

            while (true) {
                SSLSocket clientSocket = (SSLSocket) serverSocket.accept();
                System.out.println("Client connecté : " + clientSocket.getInetAddress());

//                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {
//                    writer.write("Connexion TLS établie avec succès !");
//                    writer.newLine();
//                    writer.flush();
//                }

                // Dispatcher : chaque client est traité par un thread
                pool.execute(new ClientRunnable(clientSocket));
            }
        } catch (IOException e) {
            logger.error("********Erreur de lancement du serveur*******");
        } catch (Exception e) {
            logger.error("********Erreur lors de la création du serveur SSL pour connexion TLS*******", e);
        }
    }
}
