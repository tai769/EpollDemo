package com.qiu.optimization;

import com.qiu.demo.EventHandler;

import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;

public class LoggingEventHandler implements EventHandler {
    @Override
    public void handle(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        System.out.println("[LOG] Worker " + Thread.currentThread().getName() +
                " received an event for channel: " + channel.getRemoteAddress());
        // 它可以只打印日志，或者在打印日志后委托给另一个Handler处理
        // new ReadEventHandler().handle(key);
    }
}
