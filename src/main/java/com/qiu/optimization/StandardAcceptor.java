package com.qiu.optimization;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StandardAcceptor implements Runnable{
    private final  int port;
    private final DispatchStrategy dispatchStrategy;
    private final SubReactor[] subReactors;

    private ServerSocketChannel serverSocketChannel;

    public StandardAcceptor(int port, SubReactor[] subReactors, DispatchStrategy dispatchStrategy){
        this.port = port;
        this.dispatchStrategy = dispatchStrategy;
        this.subReactors = subReactors;
    }

    //提供一个注册方法，供mainReactor调用
    public void register(Selector selector) throws IOException {
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.socket().bind(new InetSocketAddress(port));
        serverSocketChannel.configureBlocking(false);
        SelectionKey sk = serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        sk.attach(this);// 将自身附加到key上
        System.out.println("Acceptor strategy registered on port: " + port);
    }
    @Override
    public void run() {
        try{
            SocketChannel channel = serverSocketChannel.accept();
            if (channel != null){
                System.out.println("Accepted a new connection from: " + channel.getRemoteAddress());
                channel.configureBlocking(false);

                //使用策略来选择Worker
                SubReactor worker = dispatchStrategy.choose(subReactors);
                if (worker != null){
                    worker.register(channel);
                    System.out.println("Dispatched connection to: " + worker.getThreadName());
                }else {
                    System.err.println("No worker available, closing connection.");
                    channel.close();
                }
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
