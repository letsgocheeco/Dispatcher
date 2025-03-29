package org.helmo.protocol.strategy.client;

import org.helmo.model.UserFile;
import org.helmo.protocol.Protocols;
import org.helmo.service.ServiceProvider;
import org.helmo.service.task.TaskService;
import org.helmo.thread.ClientRunnable;

import java.security.NoSuchAlgorithmException;
import java.util.List;

public class DownloadProtocol extends ClientProtocol {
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
        var user = serviceProvider.getAuthService().getUser(sender.getUsername());
        var giveUserFile = user.getFilebyName(args.get(0));
        if (giveUserFile.isEmpty()) {
            sender.sendProtocol(Protocols.MSG_DOWNLOAD_ERROR);
            return;
        }
        UserFile userFile = giveUserFile.get();
        try {
            String hashFileName = serviceProvider.getFileService().hashFileNameSHA3(args.get(0));
            if (!serviceProvider
                    .getTaskService()
                    .addTask(
                            TaskService.TASK_GET_TYPE,
                            sender.getUsername(),
                            List.of(hashFileName, args.get(0)),
                            userFile.getContainerId()
                    )) {
                sender.sendProtocol(Protocols.MSG_DOWNLOAD_ERROR);
            }
        } catch (NoSuchAlgorithmException e) {
            sender.sendProtocol(Protocols.MSG_DOWNLOAD_ERROR);
        }
    }
}
