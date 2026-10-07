package com.laxmi.ai;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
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
    private final McpSyncClient mcpSyncClient;

    public ChatService(ChatClient.Builder builder,
                       ToolCallbackProvider mcpTools,
                       List<McpSyncClient> mcpSyncClients) {
        this.chatClient = builder.defaultTools(mcpTools).build();
        this.mcpSyncClient = mcpSyncClients.get(0);
    }

    public String chat(String message) {

        String guidelines = readTaskGuidelines();

        String SYSTEM_PROMPT = """
                You are a task management assistant.
                
                Use the following task management guidelines whenever they are relevant to the user's question.
                TASK GUIDELINES:
                %s
                """.formatted(guidelines);

        history.add(new UserMessage(message));

        String response = chatClient.prompt()
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .system(SYSTEM_PROMPT)
                .messages(history)
                .call()
                .content();

        history.add(new AssistantMessage(response));

        return response;
    }

    public String readTaskGuidelines() {
        McpSchema.ReadResourceResult results =
                mcpSyncClient.readResource(
                        McpSchema.ReadResourceRequest
                                .builder("task://guidelines")
                                .build()
                );

        McpSchema.TextResourceContents contents =
                (McpSchema.TextResourceContents) results.contents().getFirst();

        return contents.text();
    }

    public String planDay(String hours) {
        McpSchema.GetPromptResult result = mcpSyncClient.getPrompt(
                McpSchema.GetPromptRequest
                        .builder("plan_day")
                        .arguments(Map.of("availableHours",hours))
                        .build()
        );

        McpSchema.TextContent content =
                (McpSchema.TextContent) result.messages().getFirst().content();

        String generatedPrompt = content.text();

        return chatClient.prompt()
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .user(generatedPrompt)
                .call()
                .content();
    }
}
