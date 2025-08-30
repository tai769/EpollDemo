package com.qiu.demo;


import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

/**
 * 角色3: AcceptEventHandler (具体的处理器，处理ACCEPT事件)
 */
public class AcceptEventHandler implements EventHandler{
    private  final Selector selector;
    public AcceptEventHandler(Selector selector)
    {
        this.selector = selector;
    }

    @Override
    public void handle(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel socketChannel = serverChannel.accept();
        if (socketChannel != null){
            System.out.println("Accepted new connection from: " + socketChannel.getRemoteAddress());
            socketChannel.configureBlocking(false);
            // **关键：为新的连接创建了一个新的ReadEventHandler**
            // 并将这个新的Handler附加到新的SelectionKey上
            SelectionKey newKey = socketChannel.register(selector, SelectionKey.OP_READ);
            newKey.attach(new ReadEventHandler());
        }

    }
}
