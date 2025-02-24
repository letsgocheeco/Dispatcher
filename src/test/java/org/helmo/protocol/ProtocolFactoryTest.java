package org.helmo.protocol;

import org.helmo.exception.ProtocolNotFoundException;
import org.helmo.protocol.strategy.ProtocolHandler;
import org.helmo.protocol.strategy.ProtocolStrategy;
import org.helmo.protocol.strategy.RegisterProtocol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolFactoryTest {

    private final ProtocolFactory factory = new ProtocolFactory();

    @Test
    void decodeProtocole_register_valid() {
        // Cas valide
        String validMessage = "REGISTER User123 StrongPass$123\r\n";
        ProtocolHandler protocol = factory.decodeProtocole(validMessage);

        // Vérifie qu'on a bien un RegisterProtocol
        assertInstanceOf(RegisterProtocol.class, protocol);
    }

    @Test
    void decodeProtocole_register_invalidUsername() {
        // Username trop court (< 5 caractères)
        String shortUsername = "REGISTER Usr Passw0rd123\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(shortUsername));

        // Username trop long (> 20 caractères)
        String longUsername = "REGISTER ThisUsernameIsTooLong Passw0rd123\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(longUsername));
    }

    @Test
    void decodeProtocole_register_invalidPassword() {
        // Password trop court (< 5 caractères)
        String shortPassword = "REGISTER User123 Pw\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(shortPassword));

        // Password trop long (> 50 caractères)
        String longPassword = "REGISTER User123 ThisPasswordIsWayTooLongToBeValidAndMustFailssssssq\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(longPassword));

        // Password contenant un espace (interdit)
        String passwordWithSpace = "REGISTER User123 Pass word123\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(passwordWithSpace));

        // Password contenant un caractère interdit (!, ", #)
        String passwordWithForbiddenChar = "REGISTER User123 Password!123\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(passwordWithForbiddenChar));
    }

    @Test
    void decodeProtocole_register_missingEOL() {
        // Message sans \r\n en fin de ligne (doit être invalide)
        String missingEOL = "REGISTER User123 Passw0rd123";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(missingEOL));
    }

    @Test
    void decodeProtocole_register_unexpectedCommand() {
        // Commande inconnue
        String unknownCommand = "LOGIN User123 Passw0rd123\r\n";
        assertThrows(ProtocolNotFoundException.class, () -> factory.decodeProtocole(unknownCommand));
    }
}
