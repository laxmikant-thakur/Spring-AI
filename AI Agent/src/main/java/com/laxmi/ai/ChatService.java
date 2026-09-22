package com.laxmi.ai;

import com.laxmi.ai.tools.CalculatorTool;
import com.laxmi.ai.tools.CurrencyExchangeTool;
import com.laxmi.ai.tools.WeatherTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final CalculatorTool calculatorTool;
    private final WeatherTool weatherTool;
    private final CurrencyExchangeTool currencyExchangeTool;


    private final List<HistoryMessage> history= new ArrayList<>();
    //private final List<Message> history= new ArrayList<>();

    private static final String SYSTEM_PROMPT =
//            """
//            You are a Spring Boot Educator and You have only idea about this topic.\s
//            If someone asks you some beyond this, answer him you don't know.\s
//            If topic is in your range explain that topic in 1 line.
//           \s""";


            """
             You are a helpful AI assistant with access to external tools.
                   \s
                     Follow these rules:
                     1. For arithmetic calculations, ALWAYS use the calculator tool.
                     2. For current weather, ALWAYS use the current Weather tool.
                     3. For currency conversion or exchange rates, ALWAYS use the currency Exchange tool.
                     4. You may call multiple tools when solving a multi-step request.
                     5. After receiving tool results, explain the answer naturally.
                     6. Never invent current weather or exchange-rate information.
           \s""";

    public ChatService(ChatClient.Builder builder, CalculatorTool calculatorTool,
                       CurrencyExchangeTool currencyExchangeTool, WeatherTool weatherTool) {
        this.chatClient = builder.build();
        this.calculatorTool = calculatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyExchangeTool;
    }


    private List<Message> getSpringMessages() {

        return history.stream()
                .map(message -> {
                    if (message.role().equals("user")) {
                        return (Message) new UserMessage(message.content());
                    }

                    return (Message) new AssistantMessage(message.content());
                })
                .toList();
    }

    public String chat(String message) {

//        String output = chatClient.prompt()
//                .user(message)
//                .call()
//                .content();


        //history.add(new UserMessage(message));
        history.add(new HistoryMessage("user", message));

//        String output = chatClient.prompt()
//                .system(SYSTEM_PROMPT)
//                .messages(history)
//                .tools(calculatorTool, weatherTool, currencyExchangeTool)
//                .call()
//                .content();

//        String output = chatClient.prompt()
//                .system(SYSTEM_PROMPT)
//                .messages(getSpringMessages())
//                .tools(calculatorTool, weatherTool, currencyExchangeTool)
//                .call()
//                .content();

        //For Model which return reasoning with response
        String output = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(getSpringMessages())
                .tools(calculatorTool, weatherTool, currencyExchangeTool)
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .call()
                .content();

        history.add(new HistoryMessage("assistant", output));

//        history.add(new AssistantMessage(message));

        return output;
    }
}
