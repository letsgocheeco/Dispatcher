package org.helmo.protocol.strategy.udp;

import org.helmo.service.ServiceProvider;
import org.helmo.thread.UdpListenerRunnable;

import java.util.List;

public class AliveProtocol extends UdpProtocol {
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public AliveProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(UdpListenerRunnable sender, List<String> args) {
        serviceProvider.getContainerService().startContainer(args.get(0), sender.getSenderIp(), Integer.parseInt(args.get(1)));
    }
}
