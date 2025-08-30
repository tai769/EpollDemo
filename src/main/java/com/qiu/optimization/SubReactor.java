package com.qiu.optimization;

import com.qiu.demo.EventHandler;
import com.qiu.demo.ReadEventHandler;

import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class SubReactor implements Runnable{
    private final Selector selector;
    private final String threadName;
    private final EventHandler eventHandler;

    public SubReactor(EventHandler eventHandler) throws IOException {
        this.selector = Selector.open();
        this.threadName = "SubReactor-" + this.hashCode();
        this.eventHandler = eventHandler; // 保存这个工人的专属技能
        System.out.println("Created a worker (" + threadName + ") specialized for: " + eventHandler.getClass().getSimpleName());
    }

    public String getThreadName(){
        return this.threadName;
    }

    public void register(SocketChannel channel) throws ClosedChannelException {
        SelectionKey sk = channel.register(selector, SelectionKey.OP_READ);
        sk.attach(this.eventHandler);
        selector.wakeup();
    }

    @Override
    public void run() {
        Thread.currentThread().setName(threadName);
        try{
            while(!Thread.interrupted()){
                selector.select();
                Set<SelectionKey> selected = selector.selectedKeys();
                Iterator<SelectionKey> it = selected.iterator();
                while (it.hasNext()){
                    SelectionKey key = it.next();
                    EventHandler handler =(EventHandler) key.attachment();
                    if (handler != null){
                        handler.handle(key);
                    }
                }
                it.remove();
            }
        }catch (IOException ex){
            ex.printStackTrace();
        }
    }
}
