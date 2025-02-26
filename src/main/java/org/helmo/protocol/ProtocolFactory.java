package org.helmo.protocol;

import org.helmo.exception.ProtocolNotFoundException;
import org.helmo.protocol.strategy.LoginProtocol;
import org.helmo.protocol.strategy.ProtocolHandler;
import org.helmo.protocol.strategy.ProtocolStrategy;
import org.helmo.protocol.strategy.RegisterProtocol;

import java.util.List;

public class ProtocolFactory {

    public static final List<ProtocolStrategy> protocols = List.of(
        new RegisterProtocol(),
            new LoginProtocol()
    );

    public ProtocolHandler decodeProtocole(String message){
        return protocols.stream()
                .filter(protocol -> protocol.matches(message))
                .findFirst()
                .orElseThrow(() -> new ProtocolNotFoundException("Protocole inconnu pour le message : " + message));
    }
}
