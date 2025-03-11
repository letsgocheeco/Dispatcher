package org.helmo.security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.Program;

import javax.net.ssl.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

public class SSLConnexionImpl implements SSLConnexion {

    private static final String FORMAT_PKCS12 = "JKS";
    private static final String TLS_PROTOCOL = "TLS";
    private static final String ALGO_SUNX509 = "SunX509";
    private static final String PATH_FILE_CERTIFICATE = Program.RESSOURCES_PATH + "labs25.swi.ovh.p12";
    private static final String PWD_CERTIFICATE = "labo2025";
    private final int port;
    private SSLServerSocket serverSocket;

    public SSLConnexionImpl(int givenPort) {
        this.port = givenPort;
    }

    @Override
    public SSLServerSocket getSSLServerSocket() throws GeneralSecurityException, IOException {
        // Charger le keystore au format PKCS12
        KeyStore keyStore = KeyStore.getInstance(FORMAT_PKCS12);
        keyStore.load(new FileInputStream(PATH_FILE_CERTIFICATE), PWD_CERTIFICATE.toCharArray());

        // Initialiser le KeyManagerFactory
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(ALGO_SUNX509);
        kmf.init(keyStore, PWD_CERTIFICATE.toCharArray());

        // Initialiser le TrustManagerFactory (pour vérifier le client)
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(ALGO_SUNX509);
        tmf.init(keyStore);

        // Configurer SSLContext
        SSLContext sslContext = SSLContext.getInstance(TLS_PROTOCOL);
        sslContext.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);

        // Créer le socket sécurisé
        SSLServerSocketFactory ssf = sslContext.getServerSocketFactory();
        this.serverSocket = (SSLServerSocket) ssf.createServerSocket(port);

        // Exiger que le client présente un certificat
        this.serverSocket.setNeedClientAuth(false);
        return this.serverSocket;
    }

    @Override
    public void close() throws IOException {
        this.serverSocket.close();
    }
}
