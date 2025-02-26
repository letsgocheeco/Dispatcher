package org.helmo.protocol.strategy;

import java.util.List;

public class RegisterProtocol extends ProtocolStrategy {

    private static final String TYPE = "REGISTER";

    public RegisterProtocol() {
        super("^REGISTER\\s+([A-Za-z0-9]{5,20})\\s+([\\x24-\\xFF&&[^!\"#\\x20]]{5,50})\\r\\n$"); // Regex avec groupes dynamiques
    }

    @Override
    public void handleRequest() {
        String username = this.getGroup(1); // 1er groupe = Nom d'utilisateur
        String password = this.getGroup(2); // 2e groupe = Mot de passe

        //todo save username and password in json file
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
