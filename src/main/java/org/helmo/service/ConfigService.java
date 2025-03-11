package org.helmo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.Program;
import org.helmo.model.Config;

import java.io.File;
import java.io.IOException;

public class ConfigService {

    private static final Logger logger = LogManager.getLogger(ConfigService.class);
    private static final String CONFIG_FILE = Program.RESSOURCES_PATH + "config.json";

    private final ObjectMapper objectMapper;
    private Config config;

    public ConfigService() {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Format JSON lisible
        loadConfig();
    }

    /**
     * Charge la configuration depuis le fichier JSON
     */
    private void loadConfig() {
        File file = new File(CONFIG_FILE);
        try {
            config = objectMapper.readValue(file, Config.class);
        } catch (IOException e) {
            logger.error("Erreur lors du chargement de la configuration : {}", e.getMessage());
        }
    }

    /**
     * Sauvegarde la configuration actuelle dans le fichier JSON.
     */
    public void saveConfig() {
        try {
            objectMapper.writeValue(new File(CONFIG_FILE), config);
        } catch (IOException e) {
            logger.error("Erreur lors de la sauvegarde de la configuration : {}", e.getMessage());
        }
    }

    /**
     * Retourne la configuration actuelle.
     */
    public Config getConfig() {
        return config;
    }

}
