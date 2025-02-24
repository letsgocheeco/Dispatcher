package org.helmo;

import org.helmo.protocol.ProtocolFactory;
import org.helmo.protocol.strategy.ProtocolHandler;
import org.helmo.protocol.strategy.RegisterProtocol;


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        ProtocolFactory factory = new ProtocolFactory();
        String validMessage = "REGISTER User123 StrongPass$123\r\n";
        ProtocolHandler protocol = factory.decodeProtocole(validMessage);
        protocol.handleRequest();

    }
}