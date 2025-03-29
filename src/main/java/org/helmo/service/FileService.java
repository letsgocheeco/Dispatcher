package org.helmo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

public class FileService {
    private static final Logger logger = LogManager.getLogger(FileService.class);
    private static final int DEFAULT_BUFFER = 8000;
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private final String path;


    public FileService(String path) {
        this.path = path;
    }

    /**
     * Reçoit le fichier du client et le chiffre
     */
    public List<String> receiveFileAndCrypt(InputStream input, String fileName, long fileSize, String userAESKey) {
        SecretKey secretKey = decodeSecretKey(userAESKey);
        try {
            //Hasher le nom du fichier en SHA3-384
            String hashedFileName = hashFileNameSHA3(fileName);
            logger.info("********Nom de fichier hashé.**********");

            //Générer un IV aléatoire
            byte[] iv = new byte[12];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);
            logger.info("********IV aléatoire généré.**********");

            //Initialiser le chiffrement AES-GCM
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            logger.info("********Initialisation du chiffrement AES-GCM**********");

            //Lire et chiffrer le fichier
            String contentHashFile = saveCryptFile(input, fileSize, hashedFileName, cipher, iv);

            return List.of(hashedFileName, contentHashFile);
        } catch (Exception ex) {
            logger.error("Erreur d'enregistrement de fichier dans le repertoire temporaire", ex);
            return null;
        }
    }

    /**
     * Enregistre le fichier chiffré dans le repertoire temporaire
     */
    private String saveCryptFile(InputStream input, long fileSize, String hashedFileName, Cipher cipher, byte[] iv) throws Exception {
        long currentOffset = 0;
        MessageDigest digest = MessageDigest.getInstance("SHA3-384");

        try (BufferedOutputStream bosFile = new BufferedOutputStream(new FileOutputStream(path + "/" + hashedFileName));
             CipherOutputStream cos = new CipherOutputStream(bosFile, cipher)) {

            // Écriture de l'IV au début du fichier
            bosFile.write(iv);

            byte[] buffer = new byte[DEFAULT_BUFFER]; // DEFAULT_BUFFER = 4096 ou 8192 octets
            int bytesRead;

            while ((currentOffset < fileSize) && (bytesRead = input.read(buffer)) > 0) {
                cos.write(buffer, 0, bytesRead); // Chiffrement
                currentOffset += bytesRead;
            }

            cos.flush();
            cos.close(); // Ferme et génère le tag GCM final

            // Lire et hasher le fichier chiffré (IV + Données chiffrées + Tag)
            try (FileInputStream fis = new FileInputStream(path + "/" + hashedFileName)) {
                byte[] fileBuffer = new byte[DEFAULT_BUFFER];
                while ((bytesRead = fis.read(fileBuffer)) != -1) {
                    digest.update(fileBuffer, 0, bytesRead);
                }
            }
        }

        // Retourne l'empreinte SHA3-384 en hexadécimal
        return bytesToHex(digest.digest());
    }

    /**
     * Convertie un tableau de bytes en chaine Hexadécimale pour l'empreinte du fichier
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }

    public boolean sendFile(String filename, OutputStream out) {
        BufferedInputStream bisFile = null;
        int bytesReaded = 0;

        try {
            File f = new File(String.format("%s/%s", path, filename));
            long fileSize = f.length();
            if (f.exists()) {
                byte[] buffer = new byte[DEFAULT_BUFFER];
                bisFile = new BufferedInputStream(new FileInputStream(f));
                long currentOffset = 0;
                while ((currentOffset < fileSize) && (bytesReaded = bisFile.read(buffer)) > 0) {
                    out.write(buffer, 0, bytesReaded);
                    out.flush();
                    currentOffset += bytesReaded;
                }
                bisFile.close();
                return true;
            } else
                return false;
        } catch (IOException ex) {
            logger.error("Erreur d'envoi de fichier", ex);
            return false;
        }
    }

    /**
     * Retourne un objet SecretKey à partir de la clé AES du user
     *
     * @param userAESKey Clé AES du client
     * @return Instance de l'objet SecretKey
     */
    private SecretKey decodeSecretKey(String userAESKey) {
        byte[] decodedKey = Base64.getDecoder().decode(userAESKey);
        return new SecretKeySpec(decodedKey, "AES");
    }

    /**
     * Hash le nom du fichier au format SHA3-384 et retourne une chaîne hexadécimale (uniquement lettres et chiffres).
     *
     * @param fileName : Nom du fichier
     * @return Hash SHA3-384 en hexadécimal
     */
    public String hashFileNameSHA3(String fileName) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA3-384");
        byte[] hash = digest.digest(fileName.getBytes());

        // Convertir en hexadécimal
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            hexString.append(String.format("%02x", b));
        }

        return hexString.toString(); // Retourne uniquement lettres et chiffres (0-9, a-f)
    }

    /**
     * Supprime un fichier dans le répertoire spécifié.
     *
     * @param fileName Nom du fichier à supprimer.
     * @return true si le fichier a été supprimé avec succès, false sinon.
     */
    public boolean deleteFile(String fileName) {
        File file = new File(path + "/" + fileName);
        if (file.exists()) {
            if (file.delete()) {
                logger.info("Fichier supprimé avec succès : " + fileName);
                return true;
            } else {
                logger.error("Échec de la suppression du fichier : " + fileName);
                return false;
            }
        } else {
            logger.warn("Fichier introuvable : " + fileName);
            return false;
        }
    }

    /**
     * Retourne la taille d'un fichier en octets.
     *
     * @param fileName Nom du fichier.
     * @return Taille du fichier en octets, ou -1 si le fichier n'existe pas.
     */
    public long getFileSize(String fileName) {
        File file = new File(path + "/" + fileName);
        if (file.exists() && file.isFile()) {
            return file.length();
        } else {
            logger.warn("Impossible de récupérer la taille, fichier introuvable : " + fileName);
            return -1;
        }
    }

    public DecryptFile getDecryptFileService() {
        return new DecryptFileImpl(this.path);
    }

}

