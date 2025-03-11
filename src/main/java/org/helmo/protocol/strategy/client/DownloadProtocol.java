package org.helmo.protocol.strategy.client;

import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;

public class DownloadProtocol extends ClientProtocol{
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public DownloadProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        if (!sender.isAuth()) return;

        sendProtocol(sender, Protocols.MSG_DOWNLOAD_ERROR);

        //TODO
    }
}
