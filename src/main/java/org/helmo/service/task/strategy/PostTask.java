package org.helmo.service.task.strategy;

import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.List;
import java.util.Map;

public class PostTask extends Task{


    public PostTask(ServiceProvider serviceProvider, String username, String containerId, List<String> args) {
        super(serviceProvider, username, containerId, args);
    }

    @Override
    public void onExecute(ContainerRunnable containerRunnable) {
        containerRunnable.sendProtocol(Protocols.MSG_POST, Map.of("infofichier", args.get(0) + " " + args.get(1)));
        serviceProvider.getFileService().sendFile(args.get(0), containerRunnable.getOutputStream());
    }

    @Override
    public void onSuccess(ContainerRunnable containerRunnable, List<String> args) {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable != null){
            clientRunnable.sendProtocol(Protocols.MSG_POST_OK);
        }
    }

    @Override
    public void onError() {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable != null)
        {
            clientRunnable.sendProtocol(Protocols.MSG_POST_ERROR);
        }
    }
}
