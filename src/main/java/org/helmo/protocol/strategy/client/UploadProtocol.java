package org.helmo.protocol.strategy.client;

import org.helmo.model.User;
import org.helmo.protocol.Protocols;
import org.helmo.service.FileService;
import org.helmo.service.ServiceProvider;
import org.helmo.service.task.TaskService;
import org.helmo.thread.ClientRunnable;

import java.util.List;

public class UploadProtocol extends ClientProtocol {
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
        String fileName = sender.getUsername() + "." + args.get(0);
        User user = serviceProvider.getAuthService().getUser(sender.getUsername());
        fileName = user.getAvailableFileName(fileName);
        long octet = Long.parseLong(args.get(1));
        List<String> fileInfos = fileService.receiveFileAndCrypt(sender.getInputStream(), fileName, octet, user.getAesKey());
        if (fileInfos == null) {
            sender.sendProtocol(Protocols.MSG_UPLOAD_ERROR);
            return;
        }
        String hashFileName = fileInfos.get(0);
        String contentHashFile = fileInfos.get(1);
        long hashOctet = fileService.getFileSize(hashFileName);
        if (!serviceProvider
                .getTaskService()
                .addTask(
                        TaskService.TASK_POST_TYPE,
                        sender.getUsername(),
                        List.of(hashFileName, String.valueOf(hashOctet), fileName, String.valueOf(octet), contentHashFile)
                )) {
            fileService.deleteFile(hashFileName);
            sender.sendProtocol(Protocols.MSG_UPLOAD_ERROR);
        }
    }


}
