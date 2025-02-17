package com.swilabus.simplenet.thread;

import com.swilabus.simplenet.net.IController;

import java.io.*;
import java.net.Socket;
import java.nio.charset.Charset;

public class ClientRunnable implements Runnable {
    private Socket socket;
    private boolean isConnected = false;
    private BufferedReader fromClient;
    private PrintWriter toClient;
    private IController controller;

    public ClientRunnable(Socket socket, IController controller) {
        this.socket = socket;
        this.controller = controller;
    }

    public void run() {
        try {
            isConnected = true;
            fromClient = new BufferedReader(new InputStreamReader(socket.getInputStream(), Charset.forName("UTF-8")));
            toClient = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), Charset.forName("UTF-8")), true);
            while(isConnected) {
                String line = readLine(fromClient);
                System.out.printf("Received line : %s\n", line==null?"":line);
                if(line!=null) {
                    controller.newMessageEvent(line, this);
                } else isConnected = false;
            }
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }

    private String readLine(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if(line !=  null && line.length() > 2 && line.startsWith("\uFEFF"))
            return line.substring("\uFEFF".length());
        return line;
    }

    public void sendMessage(String message) {
        if(isConnected) {
            toClient.println(message);
            toClient.flush();
        }
    }

    public void startThread() {
        (new Thread(this)).start();
    }
}
