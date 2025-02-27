package org.helmo.thread;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.config.Config;
import org.helmo.config.User;
import org.helmo.security.AESUtils;
import org.helmo.security.SecurityUtils;

import java.io.*;
import java.net.Socket;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClientRunnable implements Runnable {

    private final Socket socket;
    private final Config config;
    private boolean isConnected;
    private static final Logger logger = LogManager.getLogger(ClientRunnable.class);
    private final ObjectMapper mapper;

    public ClientRunnable(Socket  givenSocket, Config givenConfig) {
        this.socket = givenSocket;
        this.config = givenConfig;
        isConnected = false;
        this.mapper = new ObjectMapper();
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
                    if (loginRequest(receivedMessage)) {
                        writer.println("LOGIN_OK");
                    } else {
                        writer.println("LOGIN_ERROR");
                    }
                } else if (receivedMessage.startsWith("REGISTER")) {
                    registerRequest(receivedMessage);
                    writer.println("LOGIN_OK");
                } else if (receivedMessage.startsWith("UPLOAD")) {
                    writer.println("UPLOAD_OK");
                } else {
                    writer.println("ERROR");
                }
            }
        } catch(IOException ex) {
            logger.error("********Erreur de connexion avec le client*******");
        }
    }

    /**
     * Ceci est juste temporaire afin de tester l'authentification
     */
    private void registerRequest(String message){
        Pattern pattern = Pattern.compile("^REGISTER\\s+(\\S+)\\s+(\\S+)$");
        Matcher matcher = pattern.matcher(message);

        if (matcher.find()) {
            String username = matcher.group(1);
            String password = matcher.group(2);
            try {
                String hash = SecurityUtils.hashPassword(password);
                String aes = AESUtils.generateAESKey();
                User user = new User(username, hash, aes, new ArrayList<>());
                config.users().add(user);
                // Sauvegarder les modifications dans le fichier
                mapper.writerWithDefaultPrettyPrinter().writeValue(new File("src/main/resources/config.json"), config);
                logger.info("Nouvel utilisateur ajouté");
            } catch (NoSuchAlgorithmException e) {
                logger.error("Erreur de génération du AES", e);
            } catch (IOException e) {
                logger.error("Problème de mise à jour du fichier config.json", e);
            }
        }
    }

    /**
     * Ceci est juste temporaire afin de tester l'authentification
     */
    private boolean loginRequest(String message){
        Pattern pattern = Pattern.compile("^LOGIN\\s+(\\S+)\\s+(\\S+)$");
        Matcher matcher = pattern.matcher(message);
        boolean isMatching = false;
        if (matcher.find()) {
            String username = matcher.group(1);
            String password = matcher.group(2);
            var allUsers = config.users();
            Optional<User> findUser = allUsers.stream().filter(user -> user.login().equals(username))
                    .findFirst();
            if (findUser.isPresent()) {
                return SecurityUtils.checkPassword(password, findUser.get().hashpass());
            }
        }
        return isMatching;
    }
}
