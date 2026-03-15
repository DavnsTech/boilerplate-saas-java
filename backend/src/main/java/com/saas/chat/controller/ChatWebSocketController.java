package com.saas.chat.controller;

import com.saas.chat.dto.ChatMessageDto;
import com.saas.chat.entity.ChatMessage;
import com.saas.chat.entity.ChatRoom;
import com.saas.chat.repository.ChatMessageRepository;
import com.saas.chat.repository.ChatRoomRepository;
import com.saas.tenant.context.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketController.class);

    private final ChatMessageRepository messageRepository;
    private final ChatRoomRepository roomRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(ChatMessageRepository messageRepository,
                                    ChatRoomRepository roomRepository,
                                    SimpMessagingTemplate messagingTemplate) {
        this.messageRepository = messageRepository;
        this.roomRepository = roomRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{roomId}")
    @SendTo("/topic/chat/{roomId}")
    public ChatMessageDto sendMessage(@DestinationVariable Long roomId,
                                       ChatMessageDto incoming,
                                       Principal principal) {

        ChatRoom room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            log.warn("Chat room not found: roomId={}", roomId);
            throw new IllegalArgumentException("Chat room not found: " + roomId);
        }

        ChatMessage message = new ChatMessage();
        message.setRoom(room);
        message.setTenantId(room.getTenantId());
        message.setSenderId(incoming.senderId());
        message.setSenderName(incoming.senderName());
        message.setContent(incoming.content());
        message.setType(ChatMessage.MessageType.TEXT);

        message = messageRepository.save(message);

        return new ChatMessageDto(
                message.getId(),
                roomId,
                message.getSenderId(),
                message.getSenderName(),
                message.getContent(),
                message.getType().name(),
                message.getCreatedAt()
        );
    }

    public void notifyUser(Long userId, Object payload) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                payload
        );
    }
}

