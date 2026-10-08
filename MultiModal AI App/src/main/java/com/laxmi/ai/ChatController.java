package com.laxmi.ai;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public String chat(
            @RequestParam("message") String message,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) throws Exception {
        return chatService.chat(message, image);
    }

    @DeleteMapping("/chat")
    public void clearChat() {
        chatService.clearHistory();
    }
}
