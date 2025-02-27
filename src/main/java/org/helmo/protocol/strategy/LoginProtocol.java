package org.helmo.protocol.strategy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.thread.ClientRunnable;

public class LoginProtocol extends ProtocolStrategy{

    private static final String TYPE = "LOGIN";
    private static final Logger logger = LogManager.getLogger(LoginProtocol.class);


    public LoginProtocol() {
        super(""); // Regex avec groupes dynamiques
    }


    @Override
    public void handleRequest() {
        String username = this.getGroup(1);
        String password = this.getGroup(2);
        logger.info("************LOGIN REQUEST**************");
        logger.info("Infos user : " + username + " password : " + password);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
