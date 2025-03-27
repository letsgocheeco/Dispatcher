package org.helmo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Base64;

public class DecryptFileImpl implements DecryptFile {

    private static final Logger logger = LogManager.getLogger(DecryptFileImpl.class);
    private static final int DEFAULT_BUFFER = 8000;
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String ALGORITHM = "SHA3-384";
    private static final int GCM_TAG_LENGTH = 128;
    private final String path;

    DecryptFileImpl(String path) {
        this.path = path;
    }

    @Override
    public boolean decryptProcess(InputStream encryptedInput, String expectedHash, String originalName,
                                              String userAESKey, long sizeFile) {
        String pathHashFile = path +"/"+expectedHash;
        String pathOrginalFile = path +"/"+originalName;
        try {
            // Sauvegarder le fichier chiffré reçu
            savefile(encryptedInput, expectedHash, sizeFile);
            // Lire le fichier chiffré et vérifier l'intégrité
            boolean isValid = verifyFileIntegrity(pathHashFile, expectedHash, userAESKey);
            File encryptedFile = new File(pathHashFile);
            // Déchiffrer le fichier et le sauvegarder
            try (OutputStream fileOutput = new FileOutputStream(pathOrginalFile);
                 InputStream fileInput = new FileInputStream(encryptedFile)) {
                decryptFile(fileInput, fileOutput, userAESKey);
                logger.info("Fichier reçu et déchiffré avec succès !");
            }

//            if (isValid) {
//                File encryptedFile = new File(pathHashFile);
//                // Déchiffrer le fichier et le sauvegarder
//                try (OutputStream fileOutput = new FileOutputStream(pathOrginalFile);
//                    InputStream fileInput = new FileInputStream(encryptedFile)) {
//                    decryptFile(fileInput, fileOutput, userAESKey);
//                }
//                logger.info("Fichier reçu et déchiffré avec succès !");
//            } else {
//                logger.error("L'intégrité du fichier a échoué !");
//            }

            return true;

        } catch (Exception ex) {
            logger.error("Une erreur s'est produit durant le processus de verification du fichier", ex);
            return false;
        }
    }

    private boolean verifyFileIntegrity(String pathHashFile, String expectedHash, String userAESKey) {
        File encryptedFile = new File(pathHashFile);
        try (FileInputStream fileInput = new FileInputStream(encryptedFile)) {
            // Lire l'IV (12 octets)
            byte[] iv = new byte[12];
            if (fileInput.read(iv) != iv.length) {
                throw new IOException("Impossible de lire correctement l'IV.");
            }
            // Lire le reste du fichier (Données chiffrées + Tag)
            byte[] encryptedData = fileInput.readAllBytes();
            // Initialiser le déchiffrement AES-GCM
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, decodeSecretKey(userAESKey), new GCMParameterSpec(128, iv));
            // Déchiffrer avec `doFinal()` pour forcer la vérification du Tag
            byte[] decryptedData = cipher.doFinal(encryptedData);
            // Vérifier l'intégrité via SHA3-384
            MessageDigest digest = MessageDigest.getInstance("SHA3-384");
            byte[] calculatedHash = digest.digest(decryptedData);
            return bytesToHex(calculatedHash).equalsIgnoreCase(expectedHash);

        } catch (AEADBadTagException e) {
            logger.error("Échec de l'authentification AES-GCM : le fichier a été altéré.", e);
            return false;
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification d'intégrité du fichier reçu", e);
            return false;
        }
    }

    public void decryptFile(InputStream encryptedInput, OutputStream outputFile, String userAESKey){
        try {
            SecretKey secretKey = decodeSecretKey(userAESKey);
            // Lire l'IV (les 12 premiers octets)
            byte[] iv = new byte[12];
            if (encryptedInput.read(iv) != iv.length) {
                throw new IOException("Impossible de lire correctement l'IV");
            }
            // Lire le reste du fichier (Données chiffrées + Tag)
            byte[] encryptedData = encryptedInput.readAllBytes();
            // Initialiser AES-GCM pour le déchiffrement
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
            // Déchiffrer
            byte[] decryptedData = cipher.doFinal(encryptedData);
            // Sauvegarde du fichier déchiffré
            outputFile.write(decryptedData);
        } catch (Exception e) {
            logger.error("Erreur lors du déchiffrage du fichier reçu", e);
        }
    }

    public boolean savefile(InputStream input, String fileName, long fileSize) {
        int bytesReceived = 0;
        BufferedOutputStream bosFile = null;

        try {
            byte[] buffer = new byte[DEFAULT_BUFFER];
            bosFile = new BufferedOutputStream(new FileOutputStream(String.format("%s/%s", path, fileName)));
            long currentOffset = 0;

            while((currentOffset < fileSize) && ((bytesReceived = input.read(buffer)) > 0)) {
                bosFile.write(buffer, 0, bytesReceived);
                currentOffset += bytesReceived;
            }
            bosFile.flush();
            bosFile.close();

            return true;
        } catch(Exception ex) {
            ex.printStackTrace();
            if(bosFile != null) { try { bosFile.close(); } catch(Exception e) {} }
            return false;
        }
    }

    private SecretKey decodeSecretKey(String userAESKey) {
        byte[] decodedKey = Base64.getDecoder().decode(userAESKey);
        return new SecretKeySpec(decodedKey, "AES");
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
