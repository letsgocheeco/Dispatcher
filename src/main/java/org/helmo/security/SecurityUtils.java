package org.helmo.security;

import org.mindrot.jbcrypt.BCrypt;

public class SecurityUtils {
    /**
     * Hacher un mot de passe avec BCrypt
     * @param plainPassword : Password en clair reçu du client
     * @return L'empreinte du mot de passe hashé
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12)); // 12 = facteur de coût
    }

    /**
     * Vérifier un mot de passe avec le hash
     * @param plainPassword : Password en clair reçu du client
     * @param hashedPassword : Password hashé contenu dans le fichier json
     * @return true si ça correspond, false sinon
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
