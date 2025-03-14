package org.helmo.protocol.strategy.client;

import org.helmo.model.UserFile;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.util.List;
import java.util.Map;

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

        //TODO
        var user = serviceProvider.getAuthService().getUser(sender.getUsername());
        var giveUserfile = user.getFilebyName(args.get(0));

        if(giveUserfile.isEmpty()){
            sendProtocol(sender, Protocols.MSG_DOWNLOAD_ERROR);
        }else{
            UserFile userFile = giveUserfile.get();
            var fileService = serviceProvider.getFileService();
            if(fileService.decryptFile(args.get(0), user.getAesKey())){
                sendProtocol(sender, Protocols.MSG_DOWNLOAD_OK, Map.of(
                        "nomfichier", args.get(0),
                        "taille", userFile.getFileName()
                ));
            }
        }
    }
}
