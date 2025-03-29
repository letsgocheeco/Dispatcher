package org.helmo.protocol.strategy.client;

import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;

public class SayonaraProtocol extends ClientProtocol {
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public SayonaraProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        sender.end();
    }
}
