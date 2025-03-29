package org.helmo.model;

public class UserFile {
    private String fileName;
    private String containerId;
    private long octet;

    public UserFile() {
        // Constructeur vide pour Jackson
    }

    public UserFile(String fileName, String containerId, long octet) {
        this.fileName = fileName;
        this.containerId = containerId;
        this.octet = octet;
    }

    // Getters et Setters
    public String getFileName() {
        return fileName;
    }

    public String getContainerId() {
        return containerId;
    }

    public long getOctet() {
        return octet;
    }
}
