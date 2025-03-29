package org.helmo.protocol.strategy;

import org.helmo.service.ServiceProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class BaseProtocol<T> {
    protected final ServiceProvider serviceProvider;
    private final Pattern pattern;

    /**
     * Constructeur qui prend la regex pour identifier le protocole.
     */
    public BaseProtocol(ServiceProvider serviceProvider, String regex) {
        this.serviceProvider = serviceProvider;
        this.pattern = Pattern.compile(regex);
    }

    /**
     * Vérifie si le message correspond à la regex du protocole.
     */
    public boolean matches(String line) {
        return pattern.matcher(line).matches();
    }


    /**
     * Exécute le protocole en extrayant les arguments et en appelant handleExecute().
     */
    public void execute(T sender, String line) {
        Matcher matcher = pattern.matcher(line);
        if (matcher.matches()) {
            List<String> args = new ArrayList<>();
            for (int i = 1; i <= matcher.groupCount(); i++) {
                args.add(matcher.group(i));
            }
            handleExecute(sender, args);
        }
    }

    /**
     * Méthode abstraite à implémenter dans les sous-classes.
     */
    protected abstract void handleExecute(T sender, List<String> args);
}
