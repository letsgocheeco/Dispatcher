package org.helmo.protocol.strategy;

public interface ProtocolHandler {
    /**
     * Méthode à implémenter par chaque protocole pour traiter le message.
     */
    void handleRequest();

    String getType();
}
