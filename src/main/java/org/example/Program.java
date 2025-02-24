package org.helmo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.net.Server;
import org.helmo.thread.ClientRunnable;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;


public class Program {

    public static final int DEFAULT_PORT = 32000;
    private static final Logger logger = LogManager.getLogger(Program.class);

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(DEFAULT_PORT)) {
            System.out.println("Serveur en attente de connexions...");
            Server server = new Server();
            ExecutorService pool = server.getPool();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connecté : " + clientSocket.getInetAddress());

                // Dispatcher : chaque client est traité par un thread
                pool.execute(new ClientRunnable(clientSocket));
            }
        } catch (IOException e) {
            logger.error("********Erreur de lancement du serveur*******");
        }
    }
}
