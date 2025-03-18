package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.protocol.Protocols;

import java.io.IOException;
import java.net.*;

public class UdpListenerRunnable implements Runnable {

    private static final Logger logger = LogManager.getLogger(UdpListenerRunnable.class);

    private final String ip;
    private final int port;
    private final String networkInterface;
    private final Protocols protocols;
    private volatile boolean running = true;
    private String senderIp;

    public UdpListenerRunnable(String ip, int port, String networkInterface, Protocols protocols) {
        this.ip = ip;
        this.port = port;
        this.networkInterface = networkInterface;
        this.protocols = protocols;
    }

    @Override
    public void run() {
        try (MulticastSocket socket = new MulticastSocket(port)) {
            InetAddress group = InetAddress.getByName(ip);
            NetworkInterface netIf = NetworkInterface.getByName(networkInterface);
            socket.joinGroup(new InetSocketAddress(group, port), netIf);

            logger.info("Écouteur multicast démarré sur le port {}", port);

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (running) {
                try {
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    senderIp = packet.getAddress().getHostAddress();
                    //logger.info("Message reçu du multicast: {} (depuis: {})", message, senderIp);
                    if (protocols.executeProtocol(this, message)) {
                        //logger.info("Protocole exécuté");
                    } else {
                        //logger.info("Protocole non trouvé");
                    }
                } catch (IOException e) {
                    if (running) {
                        logger.error("Erreur lors de la réception du paquet multicast", e);
                    }
                }
            }
            socket.leaveGroup(new InetSocketAddress(group, port), netIf);
        } catch (IOException e) {
            logger.error("Erreur lors de l'initialisation du socket multicast", e);
        }
    }

    public String getSenderIp() {
        return senderIp;
    }
}
