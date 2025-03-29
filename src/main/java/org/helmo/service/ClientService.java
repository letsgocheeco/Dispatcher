package org.helmo.service;

import org.helmo.protocol.Protocols;
import org.helmo.thread.ClientRunnable;

import javax.net.ssl.SSLSocket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ClientService {

    // Stocke les clients actifs
    private final Set<ClientRunnable> clients = Collections.synchronizedSet(new HashSet<>());

    private Protocols protocols;

    /**
     * Démarre un nouveau client en l'ajoutant dans le Set et en lançant son thread.
     */
    public void startClient(SSLSocket clientSocket) {
        ClientRunnable clientRunnable = new ClientRunnable(this, clientSocket, protocols);
        Thread clientThread = new Thread(clientRunnable);

        clients.add(clientRunnable);
        clientThread.start(); // Démarre immédiatement le client
    }

    public void remove(ClientRunnable clientRunnable) {
        clients.remove(clientRunnable);
    }

    public ClientRunnable getClient(String username) {
        synchronized (clients) {
            for (var client : clients) {
                if (client.getUsername() != null) {
                    if (client.getUsername().equals(username)) {
                        return client;
                    }
                }
            }
            return null;
        }
    }

    public void setProtocols(Protocols protocols) {
        this.protocols = protocols;
    }
}
