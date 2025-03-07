package org.helmo.service;

import org.helmo.model.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthService {

    private final ConfigService configService;

    public AuthService(ConfigService configService) {
        this.configService = configService;
    }

    /**
     * Hacher un mot de passe avec BCrypt
     *
     * @param plainPassword : Password en clair reçu du client
     * @return L'empreinte du mot de passe hashé
     */
    private String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12)); // 12 = facteur de coût
    }

    /**
     * Vérifier un mot de passe avec le hash
     *
     * @param plainPassword  : Password en clair reçu du client
     * @param hashedPassword : Password hashé contenu dans le fichier json
     * @return true si ça correspond, false sinon
     */
    private boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

    // Générer une clé AES aléatoire
    private String generateAESKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256, new SecureRandom());
        SecretKey secretKey = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }



    public boolean register(String username, String password){
        User user = configService.getConfig().getUserByUsername(username);
        if (user != null){
            return false;
        }
        String hash = this.hashPassword(password);
        String aes = null;
        try {
            aes = this.generateAESKey();
        } catch (NoSuchAlgorithmException e) {
           return false;
        }
        User newUser = new User(username, hash, aes);
        configService.getConfig().addUser(newUser);
        configService.saveConfig();
        return true;
    }

    public boolean login(String username, String password){
        User user = configService.getConfig().getUserByUsername(username);
        if (user == null){
            return false;
        }
        return this.checkPassword(password, user.getHashpass());
    }

    public User getUser(String username){
        return configService.getConfig().getUserByUsername(username);
    }
}
