package org.helmo.net;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
//    private List<ClientRunnable> clients;
//    private boolean stop = false;

    private static final int PORT = 5001;
    private ExecutorService pool;

    public Server(){
        pool = Executors.newFixedThreadPool(10);
    }

    public ExecutorService getPool() {
        return pool;
    }

}
