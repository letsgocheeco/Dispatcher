package org.helmo.protocol.strategy;

public class LoginProtocol extends ProtocolStrategy{
    private static final String TYPE = "LOGIN";

    public LoginProtocol() {
        super(""); // Regex avec groupes dynamiques
    }


    @Override
    public void handleRequest() {
        String username = this.getGroup(1);
        String password = this.getGroup(2);

        //todo match password
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
