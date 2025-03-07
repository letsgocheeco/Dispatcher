package org.helmo.model;

public class UserFile {
    private String hashName;
    private String containerId;
    private long octet;

    public UserFile() {
        // Constructeur vide pour Jackson
    }

    public UserFile(String hashName, String containerId, long octet) {
        this.hashName = hashName;
        this.containerId = containerId;
        this.octet = octet;
    }

    // Getters et Setters
    public String getHashName() { return hashName; }

    public String getContainerId() { return containerId; }
    public long getOctet() { return octet; }
}
