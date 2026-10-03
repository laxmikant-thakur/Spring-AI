package com.laxmi.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final List<Message> history = new ArrayList<>();

    public ChatService(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        this.chatClient = builder.defaultTools(mcpTools).build();
    }

    public String chat(String message) {

        history.add(new UserMessage(message));

        String response = chatClient.prompt()
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .user(message)
                .call()
                .content();

        history.add(new AssistantMessage(response));

        return response;
    }
}
