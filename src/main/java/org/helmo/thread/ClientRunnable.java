package org.helmo.thread;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.config.Config;
import org.helmo.config.User;
import org.helmo.security.AESUtils;
import org.helmo.security.SecurityUtils;

import javax.net.ssl.SSLSocket;
import java.io.*;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClientRunnable implements Runnable {

    private final SSLSocket socket;
    private final Config config;
    private boolean isConnected;
    private static final Logger logger = LogManager.getLogger(ClientRunnable.class);
    private final ObjectMapper mapper;
    private User currentUser;

    public ClientRunnable(SSLSocket givenSocket, Config givenConfig) {
        this.socket = givenSocket;
        this.config = givenConfig;
        isConnected = false;
        this.mapper = new ObjectMapper();
    }

    @Override
    public void run() {
        try(
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                InputStream inputStream = socket.getInputStream()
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
                    if(registerRequest(receivedMessage)) {
                        writer.println("LOGIN_OK");
                    }else{
                        writer.println("LOGIN_ERROR");
                    }
                } else if (receivedMessage.startsWith("UPLOAD")) {
                    if(uploadRequest(receivedMessage, inputStream)) {
                        writer.println("UPLOAD_OK");
                    }else{
                        writer.println("UPLOAD_ERROR");
                    }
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
    private boolean registerRequest(String message){
        Pattern pattern = Pattern.compile("^REGISTER\\s+(\\S+)\\s+(\\S+)$");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String username = matcher.group(1);
            String password = matcher.group(2);
            Optional<User> findUser = getUser(username);
            try {
                if(findUser.isEmpty()) {
                    createUser(password, username);
                    return true;
                }
            } catch (NoSuchAlgorithmException e) {
                logger.error("Erreur de génération du AES", e);
            } catch (IOException e) {
                logger.error("Problème de mise à jour du fichier config.json", e);
            }
        }
        return false;
    }

    /**
     * Ceci est juste temporaire afin de tester l'authentification
     */
    private boolean loginRequest(String message){
        Pattern pattern = Pattern.compile("^LOGIN\\s+(\\S+)\\s+(\\S+)$");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String username = matcher.group(1);
            String password = matcher.group(2);
            Optional<User> findUser = getUser(username);
            if (findUser.isPresent() && SecurityUtils.checkPassword(password, findUser.get().hashpass())) {
                currentUser = findUser.get();
                return true;
            }
        }
        return false;
    }

    /**
     * Ceci est juste temporaire afin de tester l'upload des fichiers
     */
    private boolean uploadRequest(String message, InputStream inputStream){
        Pattern pattern = Pattern.compile("^UPLOAD\\s+(\\S+)\\s+(\\S+)$");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String fileName = matcher.group(1);
            try (FileOutputStream fileOutputStream = new FileOutputStream(System.getProperty("user.home") + "/tmp_files")) {
//                byte[] buffer = new byte[8000];
//                int bytesRead;
//                while ((bytesRead = inputStream.read(buffer)) != -1) {
//                    fileOutputStream.write(buffer, 0, bytesRead);
//                }
//                currentUser.files().add(fileName);
//                saveUser();
                return false;
            } catch (FileNotFoundException e) {
                logger.error("File not found in workingFolderPath", e);
            } catch (IOException e) {
                logger.error("Problème d'accès au workingFolderPath", e);
            }
        }
        return false;
    }


    /**
     * Crée un nouvel utilisateur courant
     */
    private void createUser(String password, String username) throws NoSuchAlgorithmException, IOException {
        String hash = SecurityUtils.hashPassword(password);
        String aes = AESUtils.generateAESKey();
        currentUser = new User(username, hash, aes, new ArrayList<>());
        saveUser();
        logger.info("Nouvel utilisateur ajouté");
    }

    /**
     * Sauvegarder les modifications dans le fichier
     */
    private void saveUser() throws IOException{
        config.users().add(currentUser);
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File("src/main/resources/config.json"), config);
    }

    private Optional<User> getUser(String username) {
        var allUsers = config.users();
        return allUsers.stream().filter(user -> user.login().equals(username))
                .findFirst();
    }
}
