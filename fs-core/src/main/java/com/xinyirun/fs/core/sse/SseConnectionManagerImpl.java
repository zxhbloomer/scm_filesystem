package com.xinyirun.fs.core.sse;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.*;

/**
 * SSE 连接管理器实现
 */
@Slf4j
@Component
public class SseConnectionManagerImpl implements SseConnectionManager {

    private static final long SSE_TIMEOUT = 60 * 60 * 1000L;
    private static final long HEARTBEAT_INTERVAL = 25 * 1000L;

    private final ConcurrentHashMap<String, SseEmitter> connections = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ScheduledFuture<?>> heartbeatTasks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService heartbeatExecutor = Executors.newScheduledThreadPool(2);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SseEmitter createConnection(String userId) {
        log.info("Creating SSE connection for user: {}", userId);
        cleanupOldConnection(userId);

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        emitter.onCompletion(() -> {
            log.info("SSE connection completed for user: {}", userId);
            cleanup(userId);
        });
        emitter.onTimeout(() -> {
            log.warn("SSE connection timeout for user: {}", userId);
            cleanup(userId);
        });
        emitter.onError(throwable -> {
            log.warn("SSE connection error for user: {}, reason: {}", userId, throwable.getMessage());
            cleanup(userId);
        });

        connections.put(userId, emitter);
        startHeartbeat(userId, emitter);

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("{\"message\":\"SSE connection established\"}"));
        } catch (IOException e) {
            log.warn("Failed to send connection confirmation to user: {}", userId);
        }

        log.info("SSE connection created successfully for user: {}", userId);
        return emitter;
    }

    private void cleanupOldConnection(String userId) {
        SseEmitter oldEmitter = connections.remove(userId);
        if (oldEmitter != null) {
            stopHeartbeat(userId);
        }
    }

    private void cleanup(String userId) {
        stopHeartbeat(userId);
        connections.remove(userId);
    }

    private void startHeartbeat(String userId, SseEmitter emitter) {
        stopHeartbeat(userId);
        ScheduledFuture<?> task = heartbeatExecutor.scheduleAtFixedRate(() -> {
            try {
                if (!connections.containsKey(userId)) {
                    stopHeartbeat(userId);
                    return;
                }
                emitter.send(SseEmitter.event().comment("heartbeat"));
            } catch (IllegalStateException e) {
                cleanup(userId);
            } catch (IOException e) {
                cleanup(userId);
            } catch (Exception e) {
                log.error("Unexpected error in heartbeat for user: {}", userId, e);
                cleanup(userId);
            }
        }, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);
        heartbeatTasks.put(userId, task);
    }

    private void stopHeartbeat(String userId) {
        ScheduledFuture<?> task = heartbeatTasks.remove(userId);
        if (task != null && !task.isCancelled()) {
            task.cancel(false);
        }
    }

    @Override
    public void removeConnection(String userId) {
        stopHeartbeat(userId);
        SseEmitter emitter = connections.remove(userId);
        if (emitter != null) {
            try {
                emitter.complete();
            } catch (IllegalStateException e) {
                // 已关闭，忽略
            }
        }
    }

    @Override
    public void sendEvent(String userId, String eventType, Object data) {
        SseEmitter emitter = connections.get(userId);
        if (emitter == null) {
            log.warn("No active SSE connection for user: {}", userId);
            return;
        }
        try {
            String jsonData = objectMapper.writeValueAsString(data);
            emitter.send(SseEmitter.event().name(eventType).data(jsonData));
        } catch (IllegalStateException e) {
            cleanup(userId);
        } catch (IOException e) {
            cleanup(userId);
        } catch (Exception e) {
            log.error("Unexpected error sending SSE event to user: {}", userId, e);
            cleanup(userId);
        }
    }

    @Override
    public boolean hasConnection(String userId) {
        return connections.containsKey(userId);
    }

    @PreDestroy
    public void destroy() {
        heartbeatExecutor.shutdownNow();
        connections.clear();
    }
}
