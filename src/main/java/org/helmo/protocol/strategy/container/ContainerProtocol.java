package org.helmo.protocol.strategy.container;

import org.helmo.protocol.strategy.BaseProtocol;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ContainerRunnable;

public abstract class ContainerProtocol extends BaseProtocol<ContainerRunnable> {
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public ContainerProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }
}
