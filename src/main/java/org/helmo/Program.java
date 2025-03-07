package org.helmo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.model.Config;
import org.helmo.net.TcpServer;
import org.helmo.protocol.Protocols;
import org.helmo.service.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;


public class Program {

    public static final String RESSOURCES_PATH = "src/main/resources/";
    private static final Logger logger = LogManager.getLogger(Program.class);

    private static TcpServer tcpServer;

    public static void main(String[] args) {
        ConfigService configService = new ConfigService();
        initialize(configService.getConfig().getWorkingFolderPath());
        AuthService authService = new AuthService(configService);
        FileService fileService = new FileService(configService.getConfig().getWorkingFolderPath());
        ServiceProvider serviceProvider = new ServiceProvider(configService, authService, fileService);
        Protocols protocols = new Protocols(serviceProvider);
        serviceProvider.setProtocols(protocols);

        ClientService clientService = new ClientService(protocols);

        tcpServer = new TcpServer(configService.getConfig().getUnicastPort(), clientService);
        tcpServer.start();
    }

    private static void initialize(String tmpPath) {
        // Ajoute un shutdown hook pour supprimer les fichiers à la fermeture
        Runtime.getRuntime().addShutdownHook(new Thread(() -> deleteFiles(tmpPath)));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> tcpServer.end()));
    }


    /**
     * Supprime les fichiers contenu dans le dossier des fichiers temporaires
     */
    private static void deleteFiles(String tmpPath) {
        File folder = new File(tmpPath);
        if (folder.exists() && folder.isDirectory()) {
            logger.info("******Suppression des fichiers*******");
            for (File file : Objects.requireNonNull(folder.listFiles())) {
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
