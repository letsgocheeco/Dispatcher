package org.helmo.service.task.strategy;

import org.helmo.model.User;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.List;
import java.util.Map;

public class PostTask extends Task {


    public PostTask(ServiceProvider serviceProvider, String username, String containerId, List<String> args) {
        super(serviceProvider, username, containerId, args);
    }

    @Override
    public void onExecute(ContainerRunnable containerRunnable) {
         /*
         TODO
                HASH_CONTENUFICHIER
                GENERER UN CLE DE CHIFFREMENT
         */
        containerRunnable.sendProtocol(Protocols.MSG_POST,
                Map.of("infofichier",
                        args.get(0) + " " + args.get(1) + " " + "HASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENUHASHCONTENU"
                ));
        serviceProvider.getFileService().sendFile(args.get(0), containerRunnable.getOutputStream());
        serviceProvider.getFileService().deleteFile(args.get(0));
    }

    @Override
    public void onSuccess(ContainerRunnable containerRunnable, List<String> args) {
        User user = serviceProvider.getAuthService().getUser(this.username);
        user.addFile(this.args.get(2), containerRunnable.getContainerId(), Long.parseLong(this.args.get(3)));
        serviceProvider.getConfigService().saveConfig();
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable == null) return;
        clientRunnable.sendProtocol(Protocols.MSG_UPLOAD_OK);
    }

    @Override
    public void onError() {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable == null) return;
        clientRunnable.sendProtocol(Protocols.MSG_UPLOAD_ERROR);
    }
}
