package com.qiu.demo;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.util.Iterator;
import java.util.Set;

/*
* 角色1 反应器
* 整个事件驱动模型的核心，对应Epoll的While循环和事件分发逻辑*/
public class Reactor implements Runnable{

    private final Selector selector;
    private final ServerSocketChannel serverSocketChannel;

    public Reactor(int port) throws IOException {
        // epoll create
        selector = Selector.open();
        // socket  bind
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.socket().bind(new InetSocketAddress( port));
        //设置为非阻塞
        serverSocketChannel.configureBlocking(false);

        //1. 注册Accept事件
        //2. 将一个具体的EventHandler(AcceptEventHandler)附加到SelectionKey上
        SelectionKey sk = serverSocketChannel.register(selector,SelectionKey.OP_ACCEPT);
        sk.attach(new AcceptEventHandler(selector));

        System.out.println("Reactor started on port: " + port);

    }
    @Override
    public void run() {
        try{
            while (!Thread.interrupted()){
                //对应epoll_wait();
                selector.select();
                //检查所有channel是否有事件准备发生
                Set<SelectionKey> selected = selector.selectedKeys();
                Iterator<SelectionKey> it = selected.iterator();
                while (it.hasNext()){
                    SelectionKey key = it.next();
                    //对事件进行分发
                    dispatch(key);
                }
                selected.clear();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void dispatch(SelectionKey key){
        // **关键：从SelectionKey中取出附加的EventHandler**
        // 这里体现了回调：Reactor线程调用了我们之前注册的Handler的回调方法
        EventHandler eventHandler = (EventHandler) key.attachment();
        if (eventHandler != null){
            try {
                eventHandler.handle( key);
            }catch (IOException e){
                System.err.println("Error handling event: " + e.getMessage());
                try{
                    key.channel().close();
                }catch (IOException e1){
                    e1.printStackTrace();
                }
            }
        }
    }
}
