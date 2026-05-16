package com.substring.chat.controllers;

import com.substring.chat.entities.Message;
import com.substring.chat.entities.Room;
import com.substring.chat.playload.MessageRequest;
import com.substring.chat.playload.TypingRequest;
import com.substring.chat.repositories.RoomRepository;
import com.substring.chat.service.TypingService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;

@Controller
@CrossOrigin("http://localhost:5173")
public class ChatController {


    private RoomRepository roomRepository;
    private TypingService typingService;

    public ChatController(RoomRepository roomRepository, TypingService typingService) {
        this.roomRepository = roomRepository;
        this.typingService = typingService;
    }


    //for sending and receiving messages
    @MessageMapping("/sendMessage/{roomId}")// /app/sendMessage/roomId
    @SendTo("/topic/room/{roomId}")//subscribe
    public Message sendMessage(
            @DestinationVariable String roomId,
            @RequestBody MessageRequest request
    ) {

        Room room = roomRepository.findByRoomId(request.getRoomId());
        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(request.getSender());
        message.setTimeStamp(LocalDateTime.now());
        if (room != null) {
            room.getMessages().add(message);
            roomRepository.save(room);
        } else {
            throw new RuntimeException("room not found !!");
        }

        return message;


    }

    // Typing indicator endpoints
    @MessageMapping("/typing/{roomId}")
    public void handleTyping(
            @DestinationVariable String roomId,
            @RequestBody TypingRequest request
    ) {
        typingService.handleTyping(
            roomId, 
            request.getUserId(), 
            request.getUserId(), // Using userId as username, you can change this if you have separate username
            request.isTyping()
        );
    }

    @MessageMapping("/stopTyping/{roomId}")
    public void stopTyping(
            @DestinationVariable String roomId,
            @RequestBody TypingRequest request
    ) {
        typingService.stopTyping(
            roomId, 
            request.getUserId(), 
            request.getUserId()
        );
    }
}
