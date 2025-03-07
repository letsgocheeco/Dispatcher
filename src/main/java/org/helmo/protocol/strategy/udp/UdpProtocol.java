package org.helmo.protocol.strategy.udp;

import org.helmo.protocol.strategy.BaseProtocol;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.UdpListenerRunnable;

public abstract class UdpProtocol extends BaseProtocol<UdpListenerRunnable> {
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public UdpProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }
}
