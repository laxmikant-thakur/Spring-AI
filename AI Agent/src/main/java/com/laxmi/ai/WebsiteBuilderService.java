package com.laxmi.ai;

import com.laxmi.ai.tools.WebsiteTools;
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
public class WebsiteBuilderService {


    private final ChatClient chatClient;
    private final WebsiteTools websiteTools;

    private final List<Message> history= new ArrayList<>();

    private static final String SYSTEM_PROMPT = """
            Your job is to create complete static website using the available tools.
            
            Follow these rules:
            1. Create a separate directory for every website.
            2. Create index.html.
            3. Create style.css.
            4. Create script.js when javascript is useful.
            5. Build modern, beautiful and responsive websites.
            6. Use only HTML, CSS and vanilla Javascript .
            7. Do not just return website code in your response. Actually create Files using tools.
            8. After creating the website, List the project files.
            9. Read important files again if needed and fix obvious problems.
            10. Finish only when the complete website has been created.
            """;

    public WebsiteBuilderService(ChatClient.Builder builder,
                                 WebsiteTools websiteTools) {
        this.chatClient = builder.build();
        this.websiteTools = websiteTools;
    }



    public String generate(String message) {

        history.add(new UserMessage(message));


//        String output = chatClient.prompt()
//                .system(SYSTEM_PROMPT)
//                .messages(history)
//                .tools(websiteTools)
//                .call()
//                .content();


//        //For Model which return reasoning with response
        String output = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .tools(websiteTools)
                .options(
                        OpenAiChatOptions.builder()
                                .extraBody(Map.of("include_reasoning", false))
                )
                .call()
                .content();

        history.add(new AssistantMessage(message));

        return output;
    }
}
