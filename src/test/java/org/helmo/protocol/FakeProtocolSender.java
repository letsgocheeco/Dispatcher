package org.helmo.protocol;

import org.helmo.thread.ClientRunnable;

import javax.net.ssl.SSLSocket;

public class FakeProtocolSender extends ClientRunnable {
    public FakeProtocolSender() {
        super(null, null);
    }

    @Override
    public void sendProtocol(String protocol) {

    }
}
