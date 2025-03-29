package org.helmo.protocol.strategy.container;

import org.helmo.service.ServiceProvider;
import org.helmo.thread.ContainerRunnable;

import java.util.List;

public class GetOkProtocol extends ContainerProtocol {

    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public GetOkProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ContainerRunnable sender, List<String> args) {
        serviceProvider.getTaskService().onReceiveResult(sender, true, args);
    }
}
