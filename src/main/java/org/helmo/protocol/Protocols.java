package org.helmo.protocol;

import org.helmo.protocol.strategy.BaseProtocol;
import org.helmo.protocol.strategy.client.*;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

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
    private static final String ER_DOMAINE = "(" + ER_LETTRE_CHIFFRE + "|\\.){5,20}"; // domaine = 5*20 (lettre_chiffre | ".")
    private static final String ER_PORT = "(" + ER_CHIFFRE + "{1,5})"; // port = 1*5chiffre (1-65535)
    private static final String ER_TAILLE = "(" + ER_CHIFFRE + "{1,10})"; // taille = 1*10chiffre
    private static final String ER_HASH_NOMFICHIER = "(" + ER_LETTRE_CHIFFRE + "{50,200})"; // hash_nomfichier = 50*200lettre_chiffre
    private static final String ER_HASH_CONTENUFICHIER = "(" + ER_LETTRE_CHIFFRE + "{50,200})"; // hash_contenufichier = 50*200lettre_chiffre
    private static final String ER_INFO_FICHIER = ER_HASH_NOMFICHIER + ER_ESP + ER_TAILLE + ER_ESP + ER_HASH_CONTENUFICHIER; // info_fichier

    public static final String MSG_EMPTY = "";
    public static final String MSG_LOGIN_OK = "LOGIN_OK";
    public static final String MSG_LOGIN_ERROR = "LOGIN_ERROR";
    public static final String MSG_INVENTORY = "INVENTORY <nomfichier>#<taille>";
    public static final String MSG_UPLOAD_OK = "UPLOAD_OK";
    public static final String MSG_UPLOAD_ERROR = "UPLOAD_ERROR";

    private final List<BaseProtocol<?>> protocols;

    public Protocols(ServiceProvider serviceProvider) {
        protocols = List.of(
                new RegisterProtocol(serviceProvider, "REGISTER" + ER_ESP + ER_NOMUTILISATEUR + ER_ESP + ER_MOTPASSE),
                new LoginProtocol(serviceProvider, "LOGIN" + ER_ESP + ER_NOMUTILISATEUR + ER_ESP + ER_MOTPASSE),
                new CatalogueProtocol(serviceProvider, "CATALOGUE"),
                new UploadProtocol(serviceProvider, "UPLOAD" + ER_ESP + ER_NOMFICHIER + ER_ESP + ER_TAILLE),
                new SayonaraProtocol(serviceProvider, "SAYONARA")
        );
    }

    public String buildProtocol(String template, Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            template = template.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return template;
    }

    public boolean executeProtocol(ProtocolSender sender, String line){
        for (var protocol : protocols) {
            if (protocol.matches(line)) {
                if (sender instanceof ClientRunnable client && protocol instanceof ClientProtocol clientProtocol) {
                    clientProtocol.execute(client, line);
                    return true;
                }/* else if (sender instanceof ContainerRunnable container && protocol instanceof ContainerProtocol containerProtocol) {
                    containerProtocol.execute(container, line);
                    return true;
                }*/
            }
        }
        return false;
    }
}
