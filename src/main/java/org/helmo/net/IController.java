package org.helmo.net;

import org.helmo.thread.ClientRunnable;

public interface IController {
    void newMessageEvent(String message, ClientRunnable me);
}
