package org.helmo.service;

import java.io.InputStream;

public interface DecryptFile {

    /**
     * Procède au déchiffrement du fichier
     *
     * @param encryptedInput : InputStream du fichier reçu
     * @param expectedHash   : Contenu hashé du fichier reçu
     * @param originalName   : Nom original du fichier
     * @param userAESKey     : Clé AES de l'utilisateur
     * @param sizeFile       : Taille du fichier à traiter
     * @return true si Oui, false si Non
     */
    boolean decryptProcess(InputStream encryptedInput, String expectedHash, String originalName,
                           String userAESKey, long sizeFile);
}
