package com.talentbridge.controller;

import com.talentbridge.dto.ChatDTO;
import com.talentbridge.entity.ChatMessage;
import com.talentbridge.entity.User;
import com.talentbridge.repository.ChatMessageRepository;
import com.talentbridge.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;
    private final ChatMessageRepository chatMessageRepository;

    public ChatController(SimpMessagingTemplate messagingTemplate, UserService userService, ChatMessageRepository chatMessageRepository) {
        this.messagingTemplate = messagingTemplate;
        this.userService = userService;
        this.chatMessageRepository = chatMessageRepository;
    }

    @MessageMapping("/chat.sendMessage")
    public void processMessage(@Payload ChatDTO chatDTO, Principal principal) {
        User sender = userService.findByEmail(principal.getName());
        User recipient = userService.findByEmail(chatDTO.getRecipientEmail());

        if (sender != null && recipient != null) {
            ChatMessage msg = new ChatMessage();
            msg.setSender(sender);
            msg.setRecipient(recipient);
            msg.setContent(chatDTO.getContent());
            ChatMessage savedMsg = chatMessageRepository.save(msg);

            chatDTO.setSenderEmail(sender.getEmail());
            chatDTO.setSenderName(sender.getFullName());
            chatDTO.setTimestamp(savedMsg.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")));

            // Send to recipient
            messagingTemplate.convertAndSendToUser(
                    recipient.getEmail(), "/queue/messages", chatDTO
            );
        }
    }

    @GetMapping("/api/chat/history")
    public ResponseEntity<List<ChatDTO>> getChatHistory(@RequestParam String recipientEmail, Principal principal) {
        User user1 = userService.findByEmail(principal.getName());
        User user2 = userService.findByEmail(recipientEmail);

        if (user1 == null || user2 == null) {
            return ResponseEntity.badRequest().build();
        }

        List<ChatMessage> messages = chatMessageRepository.findChatHistory(user1, user2);
        
        List<ChatDTO> dtos = messages.stream().map(m -> {
            ChatDTO dto = new ChatDTO();
            dto.setSenderEmail(m.getSender().getEmail());
            dto.setRecipientEmail(m.getRecipient().getEmail());
            dto.setSenderName(m.getSender().getFullName());
            dto.setContent(m.getContent());
            dto.setTimestamp(m.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")));
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }
}
