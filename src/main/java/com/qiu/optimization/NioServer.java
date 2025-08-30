package com.qiu.optimization;

import com.qiu.demo.EventHandler;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


public class NioServer {
    public static void main(String[] args) throws IOException {
        System.out.println("Starting server from external configuration...");

        // 1. 读取外部配置文件
        Properties props = new Properties();
        try(InputStream input = new FileInputStream("config.properties")){
            props.load(input);
            System.out.println("Configuration loaded from config.properties.");
        }catch (IOException e){
            System.err.println("FATAL: config.properties not found! Please create it in the project root directory.");
            return;
        }

        // 2. 从配置中解析参数
        int port = Integer.parseInt(props.getProperty("server.port", "8888"));
        int workerCount = Integer.parseInt(props.getProperty("server.worker.count", "2"));
        String dispatchStrategyClassName = props.getProperty("server.dispatch.strategy", "RoundRobinDispatchStrategy");
        String[] handlerClassNames = props.getProperty("server.worker.handlers", "ReadEventHandler").split(",");


        // 3. 使用反射动态创建策略和处理器实例
        System.out.println("Creating components via reflection...");
        DispatchStrategy dispatchStrategy = createInstance(dispatchStrategyClassName);
        List<EventHandler> handlers = new ArrayList<>();
        for (String handlerClassName : handlerClassNames){
            handlers.add(createInstance(handlerClassName));
        }

        // 4. 使用 NioServerBootstrap 进行组装
        System.out.println("Assembling server using NioServerBootstrap...");
        NioServerBootstrap bootstrap = new NioServerBootstrap();
        bootstrap
                .port(port)
                .workerCount(workerCount)
                .dispatchStrategy(dispatchStrategy);

        handlers.forEach(bootstrap::addWorkerHandler);

        // 5. 启动服务器
        bootstrap.start();

        // 6. 添加关闭钩子，以便优雅停机
        Runtime.getRuntime().addShutdownHook(new Thread(bootstrap::shutdown));
    }

    private static <T> T createInstance(String className) {
        try {
            // 假设所有类都在同一个包下，如果不在，需要提供完整的包名
            String fullClassName = NioServer.class.getPackage().getName()+"."+className;
            Class<?> clazz = Class.forName(fullClassName);
            return (T) clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            System.err.println("Failed to create instance for class: " + className);
            throw new RuntimeException("Failed to create instance of " + className, e);
        }
    }
}
