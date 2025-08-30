package com.qiu.optimization;

import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Iterator;
import java.util.Set;

public class MainReactor implements Runnable{
    private final Selector selector;



    public MainReactor(StandardAcceptor acceptor) throws IOException {
        this.selector = Selector.open();
        acceptor.register(this.selector);


    }
    @Override
    public void run() {
        try{
            while (!Thread.interrupted()){
                selector.select();
                Set<SelectionKey> selected = selector.selectedKeys();
                Iterator<SelectionKey> it = selected.iterator();
                while (it.hasNext()){
                    SelectionKey key = it.next();
                    // 分发事件给附加的策略
                    Runnable handler = (Runnable) key.attachment();
                    if (handler != null){
                        handler.run();
                    }
                    it.remove();
                }

            }
        }catch (IOException ex){
            ex.printStackTrace();
        }

    }
}
