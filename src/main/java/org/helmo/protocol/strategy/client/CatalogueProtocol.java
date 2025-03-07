package org.helmo.protocol.strategy.client;

import org.helmo.model.User;
import org.helmo.model.UserFile;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;
import java.util.Map;

public class CatalogueProtocol extends ClientProtocol{
    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public CatalogueProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        if (!sender.isAuth()) return;
        User user = serviceProvider.getAuthService().getUser(sender.getUsername());
        List<UserFile> userFile = user.getFiles();
        if (userFile.isEmpty()){
            sendProtocol(sender, Protocols.MSG_EMPTY);
        } else {
            for (var file : userFile) {
                sendProtocol(sender, Protocols.MSG_INVENTORY, Map.of(
                        "nomfichier", file.getHashName(),
                        "taille", String.valueOf(file.getOctet())
                ));
            }
        }
    }
}
