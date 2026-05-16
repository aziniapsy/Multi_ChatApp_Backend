package com.substring.chat.service;

import com.substring.chat.playload.TypingIndicator;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Service
public class TypingService {

    private final SimpMessagingTemplate messagingTemplate;
    private final Map<String, Map<String, ScheduledFuture<?>>> typingTimeouts = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    public TypingService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void handleTyping(String roomId, String userId, String username, boolean typing) {
        // Initialize room map if not exists
        typingTimeouts.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>());
        
        // Cancel previous timeout for this user in this room
        ScheduledFuture<?> existingTimeout = typingTimeouts.get(roomId).remove(userId);
        if (existingTimeout != null) {
            existingTimeout.cancel(false);
        }

        if (typing) {
            // User started typing - set timeout to automatically stop typing indicator after 3 seconds
            ScheduledFuture<?> timeout = scheduler.schedule(() -> {
                stopTyping(roomId, userId, username);
            }, 3, TimeUnit.SECONDS);
            
            typingTimeouts.get(roomId).put(userId, timeout);
        }

        // Send typing indicator to all users in the room
        TypingIndicator indicator = new TypingIndicator(userId, username, typing);
        messagingTemplate.convertAndSend("/topic/typing/" + roomId, indicator);
    }

    public void stopTyping(String roomId, String userId, String username) {
        // Cancel timeout if exists
        Map<String, ScheduledFuture<?>> roomTimeouts = typingTimeouts.get(roomId);
        if (roomTimeouts != null) {
            ScheduledFuture<?> timeout = roomTimeouts.remove(userId);
            if (timeout != null) {
                timeout.cancel(false);
            }
        }

        // Send stop typing indicator
        TypingIndicator indicator = new TypingIndicator(userId, username, false);
        messagingTemplate.convertAndSend("/topic/typing/" + roomId, indicator);
    }

    public void cleanupUser(String roomId, String userId) {
        Map<String, ScheduledFuture<?>> roomTimeouts = typingTimeouts.get(roomId);
        if (roomTimeouts != null) {
            ScheduledFuture<?> timeout = roomTimeouts.remove(userId);
            if (timeout != null) {
                timeout.cancel(false);
            }
        }
    }
}
