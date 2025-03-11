package org.helmo.security;

import javax.net.ssl.SSLServerSocket;
import java.io.Closeable;
import java.io.IOException;
import java.security.GeneralSecurityException;

public interface SSLConnexion extends Closeable {

    /***
     * Retourne une instance d'un serveur SSL, afin de mettre en place
     * une connexion TLS sécurisé
     * @return Instance du serveur SSL
     */
    SSLServerSocket getSSLServerSocket() throws GeneralSecurityException, IOException;

//    /***
//     * Libère la ressource utilisé par le serveur SSL
//     * @throws Exception Génère une exception si jamais le processus échoue
//     */
//    void closeSSLServerSocket() throws Exception;
}
