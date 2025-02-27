package org.helmo.config;

import org.helmo.security.AESUtils;
import org.helmo.security.SecurityUtils;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class UserOldd {
    private final String login;
    private final String hashpass;
    private final String aesKey;
    private final List<String> files;

    public UserOldd(String givenLogin, String givenPassword) throws NoSuchAlgorithmException {
        this.login = givenLogin;
        this.hashpass = SecurityUtils.hashPassword(givenPassword); // Hachage du password
        this.aesKey = AESUtils.generateAESKey(); // Génération de la clé AES
        this.files = new ArrayList<>();
    }


    public String getLogin() {
        return login;
    }

    public String getHashpass() {
        return hashpass;
    }

    public String getAesKey() {
        return aesKey;
    }

    public List<String> getFiles() {
        return new ArrayList<>(files);
    }
}
