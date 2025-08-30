package com.qiu.optimization;

import com.qiu.demo.EventHandler;
import com.qiu.demo.ReadEventHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 服务器引导类 (Server Bootstrap) - 封装了所有配置和启动逻辑的“上下文”
 */
public class NioServerBootstrap {

    private int port = 8888;
    private int workerCount = 2;
    private DispatchStrategy dispatchStrategy = new RoundRobinDispatchStrategy();
    private final List<EventHandler> workerHandlers = new ArrayList<>();

    private ExecutorService workerPool;
    private Thread mainReactorThread;

    public NioServerBootstrap port(int port) {
        this.port = port;
        return this;
    }

    public NioServerBootstrap workerCount(int workerCount) {
        this.workerCount = workerCount;
        return this;
    }

    public NioServerBootstrap dispatchStrategy(DispatchStrategy dispatchStrategy) {
        this.dispatchStrategy = dispatchStrategy;
        return this;
    }

    public NioServerBootstrap addWorkerHandler(EventHandler handler) {
        this.workerHandlers.add(handler);
        return this;
    }

    public void start() throws IOException {
        System.out.println("Bootstrap is starting the server...");

            if (workerHandlers.isEmpty()){
                workerHandlers.add(new ReadEventHandler());
                System.out.println("No worker handler specified, using default ReadEventHandler.");
            }
            int actualWorkerCount = Math.max(workerCount,workerHandlers.size());
            SubReactor[] workers = new SubReactor[actualWorkerCount];
            for (int i = 0; i < actualWorkerCount; i++){
                EventHandler handler = workerHandlers.get(i % workerHandlers.size());
                workers[i] = new SubReactor(handler);
            }
            this.workerPool = Executors.newFixedThreadPool(actualWorkerCount);
            for (SubReactor worker : workers){
                workerPool.execute(worker);
            }
            System.out.println("Worker thread pool started.");
            StandardAcceptor acceptor = new StandardAcceptor(port, workers, dispatchStrategy);
            MainReactor mainReactor = new MainReactor(acceptor);
            this.mainReactorThread = new Thread(mainReactor, "MainReactorThread");
            mainReactorThread.start();
            System.out.println("NioServerBootstrap started successfully on port " + port);
    }
    public void shutdown(){
        System.out.println("Shutting down server...");
        if (mainReactorThread != null){
            mainReactorThread.interrupt();
        }
        if (workerPool != null){
            workerPool.shutdown();
            try {
                if (!workerPool.awaitTermination(5, TimeUnit.SECONDS)){
                    workerPool.shutdownNow();
                }
            }catch (InterruptedException e){
                workerPool.shutdownNow();
            }
        }
        System.out.println("Server shutdown complete.");
    }

}
