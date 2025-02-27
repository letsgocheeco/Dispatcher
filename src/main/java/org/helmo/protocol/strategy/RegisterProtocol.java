package org.helmo.protocol.strategy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class RegisterProtocol extends ProtocolStrategy {

    private static final String TYPE = "REGISTER";
    private static final Logger logger = LogManager.getLogger(RegisterProtocol.class);


    public RegisterProtocol() {
        super("^REGISTER\\s+([A-Za-z0-9]{5,20})\\s+([\\x24-\\xFF&&[^!\"#\\x20]]{5,50})\\r\\n$"); // Regex avec groupes dynamiques
    }

    @Override
    public void handleRequest() {
        String username = this.getGroup(1); // 1er groupe = Nom d'utilisateur
        String password = this.getGroup(2); // 2e groupe = Mot de passe

        logger.info("************REGISTER REQUEST**************");
        logger.info("Infos user : " + username + " password : " + password);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
