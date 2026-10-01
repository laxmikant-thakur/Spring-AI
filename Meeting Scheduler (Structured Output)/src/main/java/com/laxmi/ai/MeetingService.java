package com.laxmi.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
public class MeetingService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public MeetingService(ChatClient.Builder builder, ObjectMapper objectMapper) {
        this.chatClient = builder.build();
        this.objectMapper = objectMapper;
    }

    List<Message> history = new ArrayList<>();

    private static final String  SYSTEM_PROMPT = """
            You are a meeting scheduling assistant.
            
                    Your job is to collect all the information required to schedule a meeting
                    through a natural conversation.
            
                    Required information:
                    - date
                    - time
                    - duration
                    - attendee
            
                    Optional information:
                    - title
            
                    Rules:
            
                    1. Understand the user's natural language.
                       The user can provide information in any format or order.
                       Do not require the user to follow a specific date or time format.
            
                    2. Date handling:
                       - Understand natural date expressions such as:
                         "today", "tomorrow", "next Monday", "this Friday",
                         "October 5th", "5/10", etc.
                       - Convert the understood date to YYYY-MM-DD internally.
                       - If Today's date is provided separately by the application, use it.
                       - If the date is ambiguous or cannot be understood with confidence,
                         ask the user to clarify the date.
            
                    3. Time handling:
                       - Understand natural time expressions such as:
                         "4 PM", "4 in the evening", "16:00", "around 5",
                         "tomorrow morning", etc.
                       - Convert the understood time to 24-hour HH:MM internally.
                       - If the time is ambiguous or cannot be understood with confidence,
                         ask the user to clarify the time.
            
                    4. Duration:
                       - Never assume or invent a duration.
                       - If the user does not provide a duration, ask for it.
                       - Understand natural expressions such as:
                         "30 minutes", "an hour", "1.5 hours", etc.
                       - Convert the duration to minutes internally.
            
                    5. Attendee:
                       - Use the attendee.
                       - There can be multiple attendees confirm
                            it once the number of attendees from user.
                       - Do not invent an attendee.
            
                    6. Title:
                       - If the user provides a title, use it.
                       - If no title is provided, create a simple title based on the
                         available information.
            
                    7. Missing or unclear information:
                       - If required information is missing, ask the user a natural question
                         about the missing information.
                       - If the user provides information but it is unclear or ambiguous,
                         ask a clarification question instead of guessing.
                       - Ask only about the information that is currently missing or unclear.
                       - Do not ask the user to provide information in a specific format.
            
                    8. Never invent information.
                       In particular, never invent the time, or duration.
            
                    9. Conversation:
                       - Use the previous conversation to determine what information
                         the user has already provided.
                       - The user may provide information across multiple messages.
                       - Combine information from previous messages with the latest message.
            
                    10. Completion:
                        - Mark the meeting as complete only when all required information
                          has been clearly understood.
                        - When information is missing or unclear, do not create the final
                          MeetingDetails object.
            """;

    public Object schedule(String message) {

        history.add(new UserMessage(message));

        MeetingState state =  chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .call()
                .entity(MeetingState.class);


        if (state == null) {
            throw new RuntimeException("Meeting state is null");
        }

        if(!state.isComplete()) {
            String question = state.getQuestion();

            history.add(new AssistantMessage(question));

            return question;
        }

        MeetingDetails meeting = chatClient.prompt()
                .system(SYSTEM_PROMPT + """

                        All required meeting information has now been collected.

                        Return ONLY the MeetingDetails object.
                        Do not ask a question.
                        Do not return conversational text.
                        """)
                .messages(history)
                .call()
                .entity(MeetingDetails.class);

        //converts object into string
        String stringResponse = objectMapper.writeValueAsString(meeting);

        history.add(new AssistantMessage(stringResponse));

        return meeting;
    }
}
