package com.qiu.demo;

import java.io.IOException;
import java.nio.channels.SelectionKey;

/**
 * 角色2: EventHandler (事件处理器接口 - 回调接口)
 */
public interface EventHandler {
    void handle(SelectionKey key) throws IOException;
}
