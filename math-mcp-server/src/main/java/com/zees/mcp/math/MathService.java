package com.zees.mcp.math;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

/**
 * MCP Math Service exposing arithmetic operations as tools.
 * Each method is automatically registered as an MCP tool
 * via Spring AI's annotation-based programming model.
 */
@Service
public class MathService {

    private static final Logger logger = LoggerFactory.getLogger(MathService.class);

    @McpTool(description = "Add two numbers")
    public int add(
            @McpToolParam(description = "First number") int a,
            @McpToolParam(description = "Second number") int b) {
        logger.info("Adding {} and {}", a, b);
        return a + b;
    }

    @McpTool(description = "Subtract two numbers")
    public int subtract(
            @McpToolParam(description = "First number") int a,
            @McpToolParam(description = "Second number") int b) {
        logger.info("Subtracting {} and {}", a, b);
        return a - b;
    }

    @McpTool(description = "Multiply two numbers")
    public int multiply(
            @McpToolParam(description = "First number") int a,
            @McpToolParam(description = "Second number") int b) {
        logger.info("Multiplying {} and {}", a, b);
        return a * b;
    }

    @McpTool(description = "Divide two numbers")
    public double divide(
            @McpToolParam(description = "Dividend") int a,
            @McpToolParam(description = "Divisor") int b) {
        logger.info("Dividing {} and {}", a, b);
        return (double) a / b;
    }

    @McpTool(description = "Raise a number to the power of another")
    public long power(
            @McpToolParam(description = "Base number") int a,
            @McpToolParam(description = "Exponent") int b) {
        logger.info("Power of {} and {}", a, b);
        return (long) Math.pow(a, b);
    }

    @McpTool(description = "Calculate the modulo of two numbers")
    public int modulo(
            @McpToolParam(description = "Dividend") int a,
            @McpToolParam(description = "Divisor") int b) {
        logger.info("Modulo of {} and {}", a, b);
        return a % b;
    }

    @McpTool(description = "Calculate the square root of a number")
    public double squareRoot(
            @McpToolParam(description = "The number to calculate square root of") double a) {
        logger.info("Square root of {}", a);
        return Math.sqrt(a);
    }
}
