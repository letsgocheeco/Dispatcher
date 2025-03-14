package org.helmo.service.task.strategy;

import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.helmo.thread.ContainerRunnable;

import java.util.List;
import java.util.Map;

public class GetTask extends Task{
    public GetTask(ServiceProvider serviceProvider, String username, String containerId, List<String> args) {
        super(serviceProvider, username, containerId, args);
    }

    @Override
    public void onExecute(ContainerRunnable containerRunnable) {
        containerRunnable.sendProtocol(Protocols.MSG_GET, Map.of("hashnomfichier", args.get(0)));
    }

    @Override
    public void onSuccess(ContainerRunnable containerRunnable, List<String> args) {
       //todo
    }

    @Override
    public void onError() {
        ClientRunnable clientRunnable = serviceProvider.getClientService().getClient(username);
        if (clientRunnable != null){
            clientRunnable.sendProtocol(Protocols.MSG_GET_ERROR);

        }
    }
}
