package org.helmo.protocol.strategy.client;

import org.helmo.model.User;
import org.helmo.protocol.Protocols;
import org.helmo.service.FileService;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;

import java.io.File;
import java.util.Base64;
import java.util.List;

public class UploadProtocol extends ClientProtocol{
    private final FileService fileService;

    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     *
     * @param serviceProvider
     * @param regex
     */
    public UploadProtocol(ServiceProvider serviceProvider, String regex) {
        super(serviceProvider, regex);
        this.fileService = serviceProvider.getFileService();

    }

    @Override
    protected void handleExecute(ClientRunnable sender, List<String> args) {
        if (!sender.isAuth()) return;
        String fileName = args.get(0);
        User user = serviceProvider.getAuthService().getUser(sender.getUsername());
        long octet = Long.parseLong(args.get(1));
        if (fileService.receiveFile(sender.getInputStream(), args.get(0), octet, user.getAesKey())){
            user.addFile(fileName, "CONTAINER-ID", octet);
            serviceProvider.getConfigService().saveConfig();
            sendProtocol(sender, Protocols.MSG_UPLOAD_OK);
        } else {
            sendProtocol(sender, Protocols.MSG_UPLOAD_ERROR);
        }
    }
}
