package org.helmo.protocol.strategy.client;

import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;

public class RegisterProtocol extends ClientProtocol {

    public RegisterProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        if (serviceProvider.getAuthService().register(args.get(0), args.get(1))){
            sender.setUsername(args.get(0));
            sendProtocol(sender, Protocols.MSG_LOGIN_OK);
        } else {
            sendProtocol(sender, Protocols.MSG_LOGIN_ERROR);
        }
    }



}
