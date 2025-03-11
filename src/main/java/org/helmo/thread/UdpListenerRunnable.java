package org.helmo.thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.protocol.Protocols;

import java.io.IOException;
import java.net.*;

public class UdpListenerRunnable implements Runnable {

    private static final Logger logger = LogManager.getLogger(UdpListenerRunnable.class);

    private final MulticastSocket socket;
    private final Protocols protocols;
    private String senderIp;
    private final boolean running = true;

    public UdpListenerRunnable(String ip, int port, String networkInterface, Protocols protocols) throws IOException {
        socket = new MulticastSocket(port);
        this.protocols = protocols;
        var group = InetAddress.getByName(ip);
        var netIf = NetworkInterface.getByName(networkInterface);
        socket.joinGroup(new InetSocketAddress(group, port), netIf);
        logger.info("Ecouteur multicast démarré sur le port {}", port);
    }

    @Override
    public void run() {
        byte[] buffer = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        while (running) {
            try {
                socket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                senderIp = packet.getAddress().getHostAddress();
                logger.info("Message reçu du multicast: {} (depuis: {})", message, senderIp);
                if (protocols.executeProtocol(this, message)) {
                    logger.info("Protocol executé");
                } else {
                    logger.info("Protocol non trouvé");
                }
            } catch (IOException e) {
                if (running) {
                    logger.error("Erreur lors de la reception du packet multicast");
                }
            }
        }
    }

    public String getSenderIp() {
        return senderIp;
    }
}
