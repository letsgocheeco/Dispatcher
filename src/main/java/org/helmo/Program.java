package org.helmo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.config.Config;
import org.helmo.net.Server;
import org.helmo.security.SSLConnexion;
import org.helmo.security.SSLConnexionImpl;
import org.helmo.thread.ClientRunnable;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import java.io.BufferedWriter;
import java.io.File;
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

    public static final String CONFIG_JSON_PATH = "src/main/resources/config.json";
    public static final String TMP_FILES_PATH = "src/main/resources/tmp_files";
    private static final Logger logger = LogManager.getLogger(Program.class);

    public static void main(String[] args) {
        ObjectMapper mapper = new ObjectMapper();
        //Recupère une instance du record 'Config'
        Config config = getConfig(mapper);
        // Ajoute un shutdown hook pour supprimer les fichiers à la fermeture
        Runtime.getRuntime().addShutdownHook(new Thread(Program::deleteFiles));

//        System.setProperty("javax.net.debug", "ssl,handshake");
        try (   SSLConnexion sslConnexion = new SSLConnexionImpl(config.unicastPort());
                SSLServerSocket sslServerSocket = sslConnexion.getSSLServerSocket()) {
            System.out.println("Serveur en attente de connexions...");
            Server server = new Server();
            ExecutorService pool = server.getPool();

            while (true) {
                SSLSocket clientSocket = (SSLSocket) sslServerSocket.accept();
                System.out.println("Client connecté : " + clientSocket.getInetAddress());

//                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {
//                    writer.write("Connexion TLS établie avec succès !");
//                    writer.newLine();
//                    writer.flush();
//                }

                // Dispatcher : chaque client est traité par un thread
                pool.execute(new ClientRunnable(clientSocket, config));
            }
        } catch (IOException e) {
            logger.error("********Erreur de lancement du serveur*******",e);
        } catch (Exception e) {
            logger.error("********Erreur lors de la création du serveur SSL pour connexion TLS*******", e);
        }
    }


    /**
     * Retourne une instance du record Config résultant des infos du fichier 'config.json'
     * @param mapper : Instance de ObjectMapper
     * @return Instance du record Config
     */
    private static Config getConfig(ObjectMapper mapper) {
        Config config = null;
        try {
            config = mapper.readValue(new File(CONFIG_JSON_PATH), Config.class);
        } catch (IOException e) {
            logger.error("********Erreur de lecture du fichier config.json*******",e);
        }
        return config;
    }

    /**
     * Supprime les fichiers contenu dans le dossier des fichiers temporaires
     */
    private static void deleteFiles() {
        File folder = new File(TMP_FILES_PATH);
        if (folder.exists() && folder.isDirectory()) {
            logger.info("******Suppression des fichiers*******");
            for (File file : folder.listFiles()) {
                try {
                    Files.deleteIfExists(file.toPath());
                    logger.info("Supprimé : " + file.getName());
                } catch (IOException e) {
                    logger.info("Erreur de suppression : " + file.getName());
                }
            }
        }
    }
}
