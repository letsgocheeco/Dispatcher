package org.helmo.service.task.strategy;

import org.helmo.model.User;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class GetTask extends Task {
    public GetTask(ServiceProvider serviceProvider, String username, String containerId, List<String> args) {
        super(serviceProvider, username, containerId, args);
    }

    @Override
    public void onExecute(ContainerRunnable containerRunnable) {
        containerRunnable.sendProtocol(Protocols.MSG_GET, Map.of("hashnomfichier", args.get(0)));
    }

    @Override
    public void onSuccess(ContainerRunnable containerRunnable, List<String> args) {
        Logger.getAnonymousLogger().info("test");
        String hashFileName = args.get(0);
        long hashOctet = Long.parseLong(args.get(1));

        var fileService = serviceProvider.getFileService();
        var inputStream = containerRunnable.getInputStream();
        fileService.receiveFile(containerRunnable.getInputStream(), hashFileName, hashOctet);
        User user = serviceProvider.getAuthService().getUser(this.username);
        /*
         TODO  -----> [Finalisation en attente car InputStream reçu est une ressource consommable
                et donc ne peut t'être utiliser qu'une seule fois.]
                HASH_CONTENUFICHIER (hashContent)
                VERIFIER LE FICHIER AVEC LA CLE DE CHIFFREMENT RECU
                String hashContent = args.get(2);

                C'est relié au Download
         */

        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        Logger.getAnonymousLogger().info("test1");
        if (clientRunnable != null) {
            Logger.getAnonymousLogger().info("test2");
            String fileName = this.args.get(1);
            if (fileService.decryptFile(fileName, user.getAesKey())) {
                Logger.getAnonymousLogger().info("test3");
                clientRunnable.sendProtocol(Protocols.MSG_DOWNLOAD_OK, Map.of(
                        "nomfichier", fileName,
                        "taille", String.valueOf(fileService.getFileSize(fileName))
                ));
                fileService.sendFile(fileName, clientRunnable.getOutputStream());
                fileService.deleteFile(fileName);
                Logger.getAnonymousLogger().info("test5");
            }
        }
        fileService.deleteFile(hashFileName);
    }

    @Override
    public void onError() {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable == null) return;
        clientRunnable.sendProtocol(Protocols.MSG_DOWNLOAD_ERROR);
    }
}
