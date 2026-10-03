package com.laxmi.ai;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TaskTools {

    private final List<String> tasks = new ArrayList<>();

    @McpTool(
            name = "create-task",
            description = "Create a new Task."
    )
    public String createTask(@McpToolParam(
            description = "Title of the task",
            required = true
    ) String title) {

        System.out.println("Creation function called. \n");

        tasks.add(title);
        return "Task created: " + title;
    }

    @McpTool(
            name = "list-all-task",
            description = "Returns a List of all the tasks."
    )
    public List<String> listAllTasks() {

        System.out.println("List All function called. \n");

        return List.copyOf(tasks);
    }


    @McpTool(
            name = "complete-task",
            description = "Mark a task as complete."
    )
    public String completeTask(@McpToolParam(
            description = "Title of the task.",
            required = true
    ) String title) {
        boolean removed = tasks.remove(title);

        System.out.println("Complete task function called. \n");

        if(removed) {
            return "Task completed: " + title;
        }
         return "Task not found: " + title;
    }

    @McpTool(
            name = "update-task",
            description = "Update a task."
    )
    public String updateTask(@McpToolParam(
            description = "Previous title of the task.",
            required = true
    ) String prevTitle, @McpToolParam(
            description = "New Title of the task.",
            required = true
    ) String newTitle) {


        int index = tasks.indexOf(prevTitle);

        System.out.println("update task function called. \n");

        if(index != -1) {
            tasks.set(index, newTitle);
            return "Task updated from: " + prevTitle + " to: " + newTitle;
        }
        return "Task not found: " + prevTitle;
    }
}
