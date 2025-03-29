package org.helmo.model;

import java.util.List;

public class Config {
    private String multicastAddress;
    private int multicastPort;
    private int unicastPort;
    private String networkInterface;
    private boolean tls;
    private String workingFolderPath;
    private List<User> users;

    public String getMulticastAddress() {
        return multicastAddress;
    }

    public int getMulticastPort() {
        return multicastPort;
    }

    public int getUnicastPort() {
        return unicastPort;
    }

    public String getNetworkInterface() {
        return networkInterface;
    }

    public boolean isTls() {
        return tls;
    }

    public String getWorkingFolderPath() {
        return workingFolderPath;
    }

    public List<User> getUsers() {
        return users;
    }

    /**
     * Recherche un utilisateur par son email (login).
     *
     * @param email Email (login) de l'utilisateur.
     * @return L'utilisateur trouvé ou null si inexistant.
     */
    public User getUserByUsername(String email) {
        if (users == null) return null; // Éviter NullPointerException
        return users.stream()
                .filter(user -> user.getLogin().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    /**
     * Ajoute un utilisateur à la liste s'il n'existe pas déjà.
     *
     * @param user L'utilisateur à ajouter.
     * @return `true` si ajouté avec succès, `false` si l'utilisateur existe déjà.
     */
    public boolean addUser(User user) {
        if (getUserByUsername(user.getLogin()) != null) {
            return false;
        }
        users.add(user);
        return true;
    }
}
