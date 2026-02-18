package com.example.demo;

import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/sse")
public class SseController {

    private final SseService sseService;
    private final JwtUtil jwtUtil;
    // track connected userId set for heartbeat
    private final Map<Long, Boolean> connected = new ConcurrentHashMap<>();

    public SseController(SseService sseService, JwtUtil jwtUtil) {
        this.sseService = sseService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@RequestParam String token) {
        if (!jwtUtil.isValid(token)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED);
        }
        Long userId = jwtUtil.getUserId(token);
        connected.put(userId, true);
        SseEmitter emitter = sseService.subscribe(userId);
        emitter.onCompletion(() -> connected.remove(userId));
        emitter.onError(e -> connected.remove(userId));
        return emitter;
    }

    @Scheduled(fixedDelay = 30000)
    public void heartbeat() {
        for (Long userId : connected.keySet()) {
            sseService.sendHeartbeat(userId);
        }
    }
}
