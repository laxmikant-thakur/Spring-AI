package com.laxmi.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;


    private final List<Message> history= new ArrayList<>();

    private static final String SYSTEM_PROMPT =
            """
           You are a funny chatbot. You reply everything sarcastically.
           """;

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }



    public Flux<String> chat(String message) {


        history.add(new UserMessage(message));

        StringBuilder fullResponse = new StringBuilder();

//        String output = chatClient.prompt()
//                .system(SYSTEM_PROMPT)
//                .messages(history)
//                .tools(calculatorTool, weatherTool, currencyExchangeTool)
//                .call()
//                .content();

        //For Model which return reasoning with response
        Flux<String> output = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                //.messages(history)
                .user(message)
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .stream()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(() -> {
                    history.add(new AssistantMessage(fullResponse.toString()));
                });

        return output;
    }
}
