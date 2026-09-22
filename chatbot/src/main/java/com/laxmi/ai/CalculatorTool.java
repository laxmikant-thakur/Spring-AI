package com.laxmi.ai;

import org.apache.commons.logging.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;


@Component
public class CalculatorTool {

    private static final Logger log = LoggerFactory.getLogger(CalculatorTool.class);

    @Tool(description = """
            Performs arithmetic operations.
            Supported operations : add, subtract, multiply, divide, mod, power.
            """)
    public double calculate(
            @ToolParam(description = "Operation : add, subtract, multiply, divide, mod, power")
            String operation,

            @ToolParam(description = "First number")
            double num1,

            @ToolParam(description = "Second number")
            double num2) {

        System.out.println("Calculator Tool called");

        switch (operation) {
            case "add" -> {
                return num1 + num2;
            }
            case "subtract" -> {
                return num1 - num2;
            }
            case "multiply" -> {
                return num1 * num2;
            }
            case "divide" -> {
                if (num2 == 0) {
                    throw new IllegalArgumentException("Cannot divide by zero.");
                }
                return num1 / num2;
            }
            case "mod" -> {
                if (num2 == 0) {
                    throw new IllegalArgumentException("Cannot calculate mod by 0.");
                }
                return num1 % num2;
            }
            case "power" -> {
                return Math.pow(num1, num2);
            }
            default -> throw new IllegalArgumentException("Unsupported operation : " + operation);
        }

    }
}
