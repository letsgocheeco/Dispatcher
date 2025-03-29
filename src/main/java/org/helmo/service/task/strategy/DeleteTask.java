package org.helmo.service.task.strategy;

import org.helmo.model.User;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.List;
import java.util.Map;

public class DeleteTask extends Task {
    public DeleteTask(ServiceProvider serviceProvider, String username, String containerId, List<String> args) {
        super(serviceProvider, username, containerId, args);
    }

    @Override
    public void onExecute(ContainerRunnable containerRunnable) {
        containerRunnable.sendProtocol(Protocols.MSG_DELETE, Map.of("hashnomfichier", args.get(0)));
    }

    @Override
    public void onSuccess(ContainerRunnable containerRunnable, List<String> args) {
        User user = serviceProvider.getAuthService().getUser(this.username);
        user.deleteFileByName(this.args.get(1));
        serviceProvider.getConfigService().saveConfig();
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable == null) return;
        clientRunnable.sendProtocol(Protocols.MSG_PURGE_OK);
    }

    @Override
    public void onError() {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable == null) return;
        clientRunnable.sendProtocol(Protocols.MSG_PURGE_ERROR);
    }
}
