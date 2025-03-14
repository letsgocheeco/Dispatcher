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

    public String getLogin() { return login; }
    public String getHashpass() { return hashpass; }
    public String getAesKey() { return aesKey; }
    public List<UserFile> getFiles() { return files; }
    public void setFiles(List<UserFile> files) { this.files = files; }
    public void addFile(String hashName, String containerId, long octet) {
        files.add(new UserFile(hashName, containerId, octet));
    }

    public Optional<UserFile> getFilebyName(String fileName) {
        return files.stream().filter(f -> f.getFileName().equals(fileName)).findFirst();
    }
}
