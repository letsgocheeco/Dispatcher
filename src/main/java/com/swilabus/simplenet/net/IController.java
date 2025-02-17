package com.swilabus.simplenet.net;

import com.swilabus.simplenet.thread.ClientRunnable;

public interface IController {
    void newMessageEvent(String message, ClientRunnable me);
}
