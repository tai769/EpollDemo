package com.qiu.demo;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;

public class ReadEventHandler implements EventHandler{
    @Override
    public void handle(SelectionKey key) throws IOException {
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        int bytesRead = socketChannel.read(buffer);
        if (bytesRead > 0){
            buffer.flip();
            byte[] receivedData = new byte[buffer.remaining()];
            buffer.get(receivedData);
            String message = new String(receivedData).trim();
            System.out.println("Received from " + socketChannel.getRemoteAddress() + ": " + message);
            // 回显
            buffer.rewind();
            socketChannel.write(buffer);
        }else if (bytesRead == -1){
            // 客户端关闭连接
            System.out.println("Client " + socketChannel.getRemoteAddress() + " disconnected.");
            key.cancel();
            socketChannel.close();
        }

    }
}
