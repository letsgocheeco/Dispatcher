package com.swilabus.simplenet.net;

import com.swilabus.simplenet.thread.ClientRunnable;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server implements IController {
    private List<ClientRunnable> clients;
    private boolean stop = false;

    public Server(int port) {
        clients = new ArrayList<ClientRunnable>();
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(port);
            System.out.printf("Server started on %s:%d\n", serverSocket.getInetAddress(), port);
            while(!stop) {
                Socket client = serverSocket.accept();
                ClientRunnable runnable = new ClientRunnable(client, this);
                clients.add(runnable);
                runnable.startThread();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (serverSocket != null) {
                    serverSocket.close();
                }
            } catch(IOException ex) {}
        }
    }

    public synchronized void newMessageEvent(String message, ClientRunnable me) {
        for(ClientRunnable c : clients) {
            if(c!= me)
                c.sendMessage(message);
        }
    }
}
