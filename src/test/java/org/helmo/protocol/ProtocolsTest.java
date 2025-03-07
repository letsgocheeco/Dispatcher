package org.helmo.protocol;

import org.helmo.protocol.strategy.client.RegisterProtocol;
import org.helmo.service.ServiceProvider;
import org.helmo.thread.ClientRunnable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLSocket;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProtocolsTest {

   /* private Protocols protocols;
    private ServiceProvider serviceProvider;
    private FakeProtocolSender clientMock;

    @BeforeEach
    void setUp() {
        serviceProvider = new ServiceProvider(); // Simule ServiceProvider
        protocols = new Protocols(serviceProvider);   // Crée l'instance de Protocols
        serviceProvider.setProtocols(protocols);

        clientMock = new FakeProtocolSender();
    }

    @Test
    void executeProtocol_ShouldExecuteRegisterProtocol() {
        // 🔹 Message REGISTER correct
        String registerMessage = "REGISTER willy 123456789\r\n";
        // 🔹 Exécute le protocole
        boolean executed = protocols.executeProtocol(clientMock, registerMessage);
        // ✅ Vérifie que le protocole a bien été exécuté
        assertTrue(executed, "Le protocole REGISTER n'a pas été exécuté");
    }

    @Test
    void executeProtocol_ShouldNotExecuteInvalidProtocol() {
        // 🔹 Message invalide
        String invalidMessage = "INVALID_COMMAND param1 param2";

        // 🔹 Exécute le protocole
        boolean executed = protocols.executeProtocol(clientMock, invalidMessage);

        assertFalse(executed, "Un protocole invalide ne devrait pas être exécuté");
    }*/
}
