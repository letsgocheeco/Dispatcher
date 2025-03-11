package org.helmo.protocol;

import org.helmo.protocol.strategy.BaseProtocol;
import org.helmo.protocol.strategy.client.*;
import org.helmo.protocol.strategy.container.*;
import org.helmo.protocol.strategy.udp.AliveProtocol;
import org.helmo.protocol.strategy.udp.UdpProtocol;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;
import org.helmo.thread.UdpListenerRunnable;

import java.util.List;
import java.util.Map;

public class Protocols {
    // Définitions standards
    private static final String ER_LETTRE = "[A-Za-z]"; // lettre [A-Z][a-z]
    private static final String ER_CHIFFRE = "[0-9]"; // chiffre [0-9]
    private static final String ER_LETTRE_CHIFFRE = "[A-Za-z0-9]"; // un chiffre ou une lettre
    private static final String ER_ESP = " "; // espace
    private static final String ER_EOL = "\\x0d\\x0a"; //  Nouvelle ligne (\r suivi de \n)
    private static final String ER_CARPASS = "[\\x24-\\xff]"; // carpass = %d36-255 ; caractère imprimable sauf !, ", # et espace

    private static final String ER_NOMUTILISATEUR = "(" + ER_LETTRE_CHIFFRE + "{5,20})"; // nomutilisateur = 5*20lettre_chiffre
    private static final String ER_MOTPASSE = "(" + ER_CARPASS + "{5,50})"; // motpasse = 5*50carpass
    private static final String ER_NOMFICHIER = "(" + ER_CARPASS + "{1,20})"; // nomfichier = 1*20carpass
    private static final String ER_DOMAINE = "([A-Za-z0-9\\.]{5,20})"; // domaine = 5*20 lettre ou chiffre ou point
    private static final String ER_PORT = "(" + ER_CHIFFRE + "{1,5})"; // port = 1*5chiffre (1-65535)
    private static final String ER_TAILLE = "(" + ER_CHIFFRE + "{1,10})"; // taille = 1*10chiffre
    private static final String ER_HASH_NOMFICHIER = "(" + ER_LETTRE_CHIFFRE + "{50,200})"; // hash_nomfichier = 50*200lettre_chiffre
    private static final String ER_HASH_CONTENUFICHIER = "(" + ER_LETTRE_CHIFFRE + "{50,200})"; // hash_contenufichier = 50*200lettre_chiffre
    private static final String ER_INFO_FICHIER = ER_HASH_NOMFICHIER + ER_ESP + ER_TAILLE; // info_fichier

    // Message vers le client
    public static final String MSG_EMPTY = "";
    public static final String MSG_LOGIN_OK = "LOGIN_OK";
    public static final String MSG_LOGIN_ERROR = "LOGIN_ERROR";
    public static final String MSG_INVENTORY = "INVENTORY";
    public static final String MSG_UPLOAD_OK = "UPLOAD_OK";
    public static final String MSG_UPLOAD_ERROR = "UPLOAD_ERROR";
    public static final String MSG_DOWNLOAD_OK = "DOWNLOAD_OK <nomfichier> <taille>";
    public static final String MSG_DOWNLOAD_ERROR = "DOWNLOAD_ERROR";
    public static final String MSG_PURGE_OK = "PURGE_OK";
    public static final String MSG_PURGE_ERROR = "PURGE_ERROR";

    // Message vers le container
    public static final String MSG_POST = "POST <infofichier>";
    public static final String MSG_POST_OK = "POST_OK";
    public static final String MSG_POST_ERROR = "POST_ERROR";
    public static final String MSG_DELETE = "DELETE <hashnomfichier>";
    public static final String MSG_DELETE_OK = "DELETE_OK";
    public static final String MSG_DELETE_ERROR = "DELETE_ERROR";
    public static final String MSG_GET = "GET <hashnomfichier>";
    public static final String MSG_GET_OK = "GET_OK <infofichier>";
    public static final String MSG_GET_ERROR = "GET_ERROR";


    private final List<BaseProtocol<?>> protocols;

    public Protocols(ServiceProvider serviceProvider) {
        protocols = List.of(
                new RegisterProtocol(serviceProvider, "REGISTER" + ER_ESP + ER_NOMUTILISATEUR + ER_ESP + ER_MOTPASSE),
                new LoginProtocol(serviceProvider, "LOGIN" + ER_ESP + ER_NOMUTILISATEUR + ER_ESP + ER_MOTPASSE),
                new CatalogueProtocol(serviceProvider, "CATALOGUE"),
                new UploadProtocol(serviceProvider, "UPLOAD" + ER_ESP + ER_NOMFICHIER + ER_ESP + ER_TAILLE),
                new DownloadProtocol(serviceProvider, "DOWNLOAD" + ER_ESP + ER_NOMFICHIER),
                new PurgeProtocol(serviceProvider, "PURGE" + ER_ESP + ER_NOMFICHIER),
                new SayonaraProtocol(serviceProvider, "SAYONARA"),
                new PostOkProtocol(serviceProvider, "POST_OK"),
                new PostErrorProtocol(serviceProvider, "POST_ERROR"),
                new DeleteOkProtocol(serviceProvider, "DELETE_OK"),
                new DeleteErrorProtocol(serviceProvider, "DELETE_ERROR"),
                new GetOkProtocol(serviceProvider, "GET_OK" + ER_ESP + ER_INFO_FICHIER),
                new GetErrorProtocol(serviceProvider, "GET_ERROR"),
                new AliveProtocol(serviceProvider, "ALIVE" + ER_ESP + ER_DOMAINE + ER_ESP + ER_PORT)
        );
    }

    public String buildProtocol(String template, Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            template = template.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return template;
    }

    public boolean executeProtocol(ClientRunnable sender, String line){
        for (var protocol : protocols) {
            if (protocol instanceof ClientProtocol clientProtocol && protocol.matches(line)) {
                clientProtocol.execute(sender, line);
                return true;
            }
        }
        return false;
    }

    public boolean executeProtocol(ContainerRunnable sender, String line){
        for (var protocol : protocols) {
            if (protocol instanceof ContainerProtocol containerProtocol && protocol.matches(line)) {
                containerProtocol.execute(sender, line);
                return true;
            }
        }
        return false;
    }

    public boolean executeProtocol(UdpListenerRunnable sender, String line){
        for (var protocol : protocols) {
            if (protocol instanceof UdpProtocol udpProtocol && protocol.matches(line)) {
                udpProtocol.execute(sender, line);
                return true;
            }
        }
        return false;
    }
}
