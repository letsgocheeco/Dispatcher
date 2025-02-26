package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;

public class ClientRunnable implements Runnable {

    private final Socket socket;
    private boolean isConnected;
    private static final Logger logger = LogManager.getLogger(ClientRunnable.class);

    public ClientRunnable(Socket  givenSocket) {
        this.socket = givenSocket;
        isConnected = false;
    }

    @Override
    public void run() {
        try(
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            isConnected = true;
            while(isConnected) {
                String receivedMessage = reader.readLine();
                logger.info("Message reçu du client : " + receivedMessage);

                // Dispatcher : traiter différents types de requêtes
                if (receivedMessage.startsWith("LOGIN")) {
                    writer.println("LOGIN_OK");
                } else if (receivedMessage.startsWith("UPLOAD")) {
//                    logger.info("UPLOAD_OK");
                    writer.println("UPLOAD_OK");
                } else {
//                    logger.info("ERROR");
                    writer.println("ERROR");
                }
            }
        } catch(IOException ex) {
            logger.error("********Erreur de connexion avec le client*******");
        }
    }
}
