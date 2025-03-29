package org.helmo.protocol.strategy.client;

import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;

public class LoginProtocol extends ClientProtocol {

    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public LoginProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        if (
                serviceProvider.getAuthService().login(args.get(0), args.get(1))
                && serviceProvider.getClientService().getClient(args.get(0)) == null
        ) {
            sender.setUsername(args.get(0));
            sender.sendProtocol(Protocols.MSG_LOGIN_OK);
        } else {
            sender.sendProtocol(Protocols.MSG_LOGIN_ERROR);
        }
    }
}
