package com.qiu.optimization;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;

public class ReadEventHandler {
    public void handle(SelectionKey key) throws IOException {
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        int bytesRead;
        try{
            bytesRead = socketChannel.read(buffer);
        }catch (Exception e){
            // 客户端强制关闭连接
            key.cancel();
            socketChannel.close();
            System.out.println("Connection closed by client: " + e.getMessage());
            return;
        }
        if (bytesRead > 0){
            buffer.flip();
            System.out.println("Worker " + Thread.currentThread().getName() + " received: " + new String(buffer.array(), 0, bytesRead).trim());
            socketChannel.write(buffer);
        }else if (bytesRead == -1){
            // 客户端正常关闭连接
            System.out.println("Client disconnected gracefully.");
            key.cancel();
            socketChannel.close();
        }
    }
}
