package kkbe.kkbe.chat.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import kkbe.kkbe.chat.ChatMessage;
import kkbe.kkbe.chat.ChatService;
import kkbe.kkbe.chat.dto.SendMessageRequest;

/**
 * REST-Schnittstelle für den Chat. Senden per POST, Verlauf per GET.
 * Neue Nachrichten werden zusätzlich über den WebSocket-Stream verteilt.
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessage send(@RequestBody SendMessageRequest request) {
        return chatService.send(request.from(), request.to(), request.text());
    }

    @GetMapping
    public List<ChatMessage> conversation(@RequestParam String a, @RequestParam String b) {
        return chatService.conversation(a, b);
    }
}
