package com.xinyirun.fs.core.sse;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE 连接管理器接口
 */
public interface SseConnectionManager {

    /**
     * 为指定用户创建 SSE 连接
     */
    SseEmitter createConnection(String userId);

    /**
     * 移除指定用户的 SSE 连接
     */
    void removeConnection(String userId);

    /**
     * 向指定用户推送 SSE 事件
     */
    void sendEvent(String userId, String eventType, Object data);

    /**
     * 判断指定用户是否有活跃连接
     */
    boolean hasConnection(String userId);
}
