package org.helmo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class User {
    private String login;
    private String hashpass;
    private String aesKey;
    private List<UserFile> files = new ArrayList<>();

    public User() {
        // Constructeur vide pour Jackson
    }

    public User(String login, String hashpass, String aesKey) {
        this.login = login;
        this.hashpass = hashpass;
        this.aesKey = aesKey;
    }

    public String getLogin() {
        return login;
    }

    public String getHashpass() {
        return hashpass;
    }

    public String getAesKey() {
        return aesKey;
    }

    public List<UserFile> getFiles() {
        return files;
    }

    public void addFile(String fileName, String containerId, long octet) {
        files.add(new UserFile(fileName, containerId, octet));
    }

    public Optional<UserFile> getFilebyName(String fileName) {
        return files.stream().filter(f -> f.getFileName().equals(fileName)).findFirst();
    }

    public String getAvailableFileName(String desiredName) {
        int counter = 1;
        String candidateName = desiredName;

        while (getFilebyName(candidateName).isPresent()) {
            candidateName = counter + "." + desiredName;
            counter++;
        }

        return candidateName;
    }

    public void deleteFileByName(String fileName) {
        for (int i = 0; i < files.size(); i++) {
            if (files.get(i).getFileName().equals(fileName)) {
                files.remove(i);
                return;
            }
        }
    }
}
