package com.swilabus.simplenet;

import com.swilabus.simplenet.net.Server;

public class Program {
    public static final int DEFAULT_PORT = 58000;

    public Program(int port) {
        new Server(port);
    }
    public static void main(String[] args) {
        if(args.length == 0)
            new Program(DEFAULT_PORT);
        else
            new Program(Integer.parseInt(args[0]));
    }
}
