package com.zees.mcp.client;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpClientApplication.class, args);
    }

    /**
     * Creates a ChatClient bean that integrates the LLM (Groq)
     * with all MCP tools discovered from connected servers.
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ToolCallbackProvider tools) {
        return chatClientBuilder
                .defaultTools(tools)
                .build();
    }

    /**
     * Runs sample queries against both MCP servers on startup.
     * Demonstrates the agent calling math tools (via stdio) and
     * weather tools (via streamable HTTP) automatically.
     */
    @Bean
    public CommandLineRunner runner(ChatClient chatClient) {
        return args -> {
            System.out.println("\n========================================");
            System.out.println("  MCP Client - Spring AI Demo");
            System.out.println("========================================\n");

            // Query 1: Math tool (stdio transport)
            System.out.println(">>> Asking: What is 15 plus 27?");
            String mathResponse = chatClient.prompt()
                    .user("What is 15 plus 27?")
                    .call()
                    .content();
            System.out.println("<<< Response: " + mathResponse);

            System.out.println();

            // Query 2: Weather tool (streamable HTTP transport)
            System.out.println(">>> Asking: What is the weather in Doha?");
            String weatherResponse = chatClient.prompt()
                    .user("What is the weather in Doha?")
                    .call()
                    .content();
            System.out.println("<<< Response: " + weatherResponse);

            System.out.println("\n========================================");
            System.out.println("  Done!");
            System.out.println("========================================\n");
        };
    }
}
