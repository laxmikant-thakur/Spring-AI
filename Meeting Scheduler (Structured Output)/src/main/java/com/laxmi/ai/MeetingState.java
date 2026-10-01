package com.laxmi.ai;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MeetingState {
    private boolean complete;
    private String question;
}
