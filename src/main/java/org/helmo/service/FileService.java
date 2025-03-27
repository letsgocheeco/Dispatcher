package org.helmo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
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
        long currentOffset = 0;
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
            String contentHashFile = saveCryptFile(input, fileSize, hashedFileName, cipher, iv, currentOffset);

            return List.of(hashedFileName, contentHashFile);
        } catch(Exception ex) {
            logger.error("Erreur d'enregistrement de fichier dans le repertoire temporaire", ex);
            return null;
        }
    }


    public boolean receiveFile(InputStream input, String fileName, long fileSize) {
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
            logger.error("Erreur lors de la reception du fichier", ex);
            if(bosFile != null) { try { bosFile.close(); } catch(Exception e) {} }
            return false;
        }
    }

    /**
     * Enregistre le fichier chiffré dans le repertoire temporaire
     * */
    private String saveCryptFile(InputStream input, long fileSize, String hashedFileName, Cipher cipher, byte[] iv, long currentOffset) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA3-384");
        try (BufferedOutputStream bosFile = new BufferedOutputStream(new FileOutputStream(path + "/" + hashedFileName));
             CipherOutputStream cos = new CipherOutputStream(bosFile, cipher)){
            bosFile.write(iv); // Sauvegarder l'IV au début du fichier
            byte[] buffer = new byte[DEFAULT_BUFFER];
            int bytesRead;
            while ((currentOffset < fileSize) && (bytesRead = input.read(buffer)) > 0) {
                cos.write(buffer, 0, bytesRead);
                digest.update(buffer, 0, bytesRead); // Mets à jour l'empreinte
                currentOffset += bytesRead;
            }
            logger.info("********Fichier bien enregistré.**********");
            cos.flush();
            bosFile.flush();
        }
        //Retourne l'empreinte SHA3-384 en hexadécimal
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
            if(f.exists()) {
                byte[] buffer = new byte[DEFAULT_BUFFER];
                bisFile = new BufferedInputStream(new FileInputStream(f));
                long currentOffset = 0;
                while((currentOffset < fileSize) && (bytesReaded = bisFile.read(buffer)) > 0) {
                    out.write(buffer, 0, bytesReaded); out.flush();
                    currentOffset+= bytesReaded;
                }
                bisFile.close();
                return true;
            } else
                return false;
        } catch(IOException ex) {
            logger.error("Erreur d'envoi de fichier", ex);
            return false;
        }
    }

    /**
     * Déchiffre le fichier du client
     */
    public boolean decryptFile(String fileName, String userAESKey) {
        SecretKey secretKey = decodeSecretKey(userAESKey);
        try {
            // Hasher le nom du fichier pour retrouver le fichier chiffré
            String hashedFileName = hashFileNameSHA3(fileName);
            File encryptedFile = new File(path + "/" + hashedFileName);

            if (!encryptedFile.exists()) {
                logger.error("Fichier chiffré non trouvé !");
                return false;
            }

            decryptProcess(fileName, encryptedFile, secretKey);

            return true;
        } catch (Exception ex) {
            logger.error("Erreur d'envoi de fichier", ex);
            return false;
        }
    }

    /**
     * Initie le processus de déchiffrement du fichier
     * @param fileName
     * @param encryptedFile
     * @param secretKey
     */
    private void decryptProcess(String fileName, File encryptedFile, SecretKey secretKey) throws IOException {
        try (FileInputStream fis = new FileInputStream(encryptedFile);
             BufferedInputStream bis = new BufferedInputStream(fis)) {

            // Lire l'IV (les 12 premiers octets)
            byte[] iv = new byte[12];
            if (bis.read(iv) != 12) {
                throw new IOException("Impossible de lire l'IV !");
            }

            logger.info("IV utilisé pour le déchiffrement : " + Base64.getEncoder().encodeToString(iv));

            // Initialiser le déchiffrement AES-GCM
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));

            // Lire et déchiffrer les données
            try (CipherInputStream cis = new CipherInputStream(bis, cipher);
                 FileOutputStream fos = new FileOutputStream(path + "/" + fileName);
                 BufferedOutputStream bos = new BufferedOutputStream(fos)) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = cis.read(buffer)) != -1) {
                    bos.write(buffer, 0, bytesRead);
                }
                bos.flush();
            }
        } catch (Exception e) {
            logger.error("Erreur d'intégrité ! Données corrompues ou clé/IV incorrects !");
        }
    }
//    private void decryptProcess(String fileName, File encryptedFile, SecretKey secretKey) throws IOException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException {
//        try (FileInputStream fis = new FileInputStream(encryptedFile);
//             BufferedInputStream bis = new BufferedInputStream(fis)) {
//            // Lire l'IV (les 12 premiers octets)
//            byte[] iv = new byte[12];
//            if (bis.read(iv) != 12) {
//                logger.error("Impossible de lire l'IV !");
//            }
//
//            // Initialiser le déchiffrement AES-GCM avec cet IV
//            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
//            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
//
//            // Déchiffrer et sauvegarder le fichier
//            try (CipherInputStream cis = new CipherInputStream(bis, cipher);
//                 FileOutputStream fos = new FileOutputStream(path + "/" + fileName);
//                 BufferedOutputStream bos = new BufferedOutputStream(fos)) {
//
//                byte[] buffer = new byte[DEFAULT_BUFFER];
//                int bytesRead;
//                while ((bytesRead = cis.read(buffer)) > 0) {
//                    bos.write(buffer, 0, bytesRead);
//                }
//                bos.flush();
//            }
//        }
//    }

    /**
     * Retourne un objet SecretKey à partir de la clé AES du user
     * @param userAESKey Clé AES du client
     * @return Instance de l'objet SecretKey
     */
    private SecretKey decodeSecretKey(String userAESKey) {
        byte[] decodedKey = Base64.getDecoder().decode(userAESKey);
        return new SecretKeySpec(decodedKey, "AES");
    }

    /**
     * Vérifie que le fichier a été bien reçu sans être altéré durant la transmission
     * @param encryptedInput : InputStream du fichier reçu
     * @param expectedHash : Contenu hashé du fichier reçu
     * @param userAESKey : Clé AES de l'utilisateur
     * @return true si Oui, false si Non
     */
    public boolean checkIntegrityReceivedFile(InputStream encryptedInput, String expectedHash, String userAESKey) {
        try {
            SecretKey secretKey = decodeSecretKey(userAESKey);
            // Lire l'IV (12 premiers octets)
            byte[] iv = new byte[12];
            encryptedInput.read(iv);

            // Initialiser le déchiffrement AES-GCM
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));

            // Déchiffrer et calculer le SHA3-384
            MessageDigest digest = MessageDigest.getInstance("SHA3-384");
            try (CipherInputStream cis = new CipherInputStream(encryptedInput, cipher)) {
                byte[] buffer = new byte[DEFAULT_BUFFER];
                int bytesRead;
                while ((bytesRead = cis.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            // Convertir l'empreinte calculée en hexadécimal
            String calculatedHash = bytesToHex(digest.digest());

            // Comparer les empreintes
            return calculatedHash.equalsIgnoreCase(expectedHash);

        } catch (Exception ex) {
            logger.error("Erreur lors de la vérification d'intégrité du fichier reçu", ex);
            return false;
        }
    }

    /**
     * Hash le nom du fichier au format SHA3-384 et retourne une chaîne hexadécimale (uniquement lettres et chiffres).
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

}

