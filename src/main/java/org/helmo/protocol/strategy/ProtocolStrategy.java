package org.helmo.protocol.strategy;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;

public abstract class ProtocolStrategy implements ProtocolHandler {
    private final Pattern pattern;
    private List<String> groups = new ArrayList<>(); // Stocke les groupes extraits

    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     */
    protected ProtocolStrategy(String regex) {
        this.pattern = Pattern.compile(regex);
    }

    /**
     * Vérifie si le message correspond à la regex du protocole.
     */
    public boolean matches(String message) {
        Matcher matcher = pattern.matcher(message);
        if (matcher.matches()) {
            extractGroups(matcher); // Remplit la liste `groups` une seule fois
            return true;
        }
        return false;
    }

    /**
     * Stocke les groupes capturés dans la liste `groups`.
     */
    private void extractGroups(Matcher matcher) {
        groups.clear(); // Réinitialiser pour éviter des restes d'anciennes captures
        for (int i = 1; i <= matcher.groupCount(); i++) {
            groups.add(matcher.group(i));
        }
    }

    /**
     * Retourne un groupe spécifique en fonction de son index (1-based).
     * Si l'index est invalide ou que `matches()` n'a pas été appelé, retourne null.
     */
    public String getGroup(int index) {
        if (index > 0 && index <= groups.size()) {
            return groups.get(index - 1); // Index 1-based
        }
        return null;
    }

    /**
     * Retourne la liste complète des groupes capturés.
     */
    public List<String> getGroups() {
        return groups;
    }

    /**
     * Retourne le Pattern associé au protocole.
     */
    public Pattern getPattern() {
        return pattern;
    }
}
