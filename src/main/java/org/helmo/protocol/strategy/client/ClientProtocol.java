package org.helmo.protocol.strategy.client;

import org.helmo.protocol.strategy.BaseProtocol;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.Map;

public abstract class ClientProtocol extends BaseProtocol<ClientRunnable> {
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public ClientProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }
}
