package org.helmo.security;

import javax.net.ssl.SSLServerSocket;
import java.io.Closeable;

public interface SSLConnexion extends Closeable {

    /***
     * Retourne une instance d'un serveur SSL, afin de mettre en place
     * une connexion TLS sécurisé
     * @return Instance du serveur SSL
     * @throws Exception : Génère une exception si jamais la création de serveur SSL échoue
     */
    SSLServerSocket getSSLServerSocket() throws Exception;

//    /***
//     * Libère la ressource utilisé par le serveur SSL
//     * @throws Exception Génère une exception si jamais le processus échoue
//     */
//    void closeSSLServerSocket() throws Exception;
}
