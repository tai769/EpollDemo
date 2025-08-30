package com.qiu.demo;

import java.io.IOException;

public class NioServer {
    public static void main(String[] args) throws IOException {
        System.out.println("Starting Reactor-based NIO Echo Server...");
        new Thread(new Reactor(8888)).start();
    }
}