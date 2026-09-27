package com.laxmi.ai;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @GetMapping("/query")
    public String ask(@RequestBody String question) {
        return chatbotService.answerUserQuery(question);
    }
}