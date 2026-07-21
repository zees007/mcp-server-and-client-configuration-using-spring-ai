# 🔌 MCP Server & Client Integration — Spring AI (Java)

A hands-on project demonstrating how to build and connect **Model Context Protocol (MCP)** servers with an AI-powered client using **Spring AI** and **Spring Boot**. This project showcases two different MCP transport mechanisms — **stdio** and **streamable HTTP** — wired together through a unified **ChatClient** agent.

> **💡 Note:** The **Weather MCP Server** fetches real-time weather information out-of-the-box using `wttr.in` (no API key required) and can optionally be configured with an [OpenWeatherMap API Key](https://openweathermap.org/api) for official API integration. The **Math MCP Server** provides mathematical utilities over stdio transport.

---

## 📐 Architecture

```
┌───────────────────────────────────────────────────────────┐
│                     mcp-client                            │
│           (Spring AI ChatClient + Groq LLM)               │
│                                                           │
│   ┌──────────────────────┐  ┌───────────────────────────┐ │
│   │ Math Server (stdio)  │  │ Weather Server (HTTP)     │ │
│   │  math-mcp-server     │  │  weather-mcp-server       │ │
│   └──────────────────────┘  └───────────────────────────┘ │
└───────────────────────────────────────────────────────────┘
```

| Component         | Module               | Transport          | Description                                                      |
|-------------------|----------------------|--------------------|------------------------------------------------------------------|
| **Math Server**   | `math-mcp-server`    | `stdio`            | Arithmetic operations (add, subtract, multiply, divide, power, modulo, square root) |
| **Weather Server**| `weather-mcp-server` | `streamable-http`  | Real-time live weather lookup via `wttr.in` or OpenWeatherMap    |
| **Client / Agent**| `mcp-client`         | —                  | ChatClient agent that discovers and calls tools automatically    |

---

## 🛠️ Tech Stack

- **[Spring AI 2.0.0](https://spring.io/projects/spring-ai)** — AI framework for Spring with MCP support
- **[Spring Boot 4.1.0](https://spring.io/projects/spring-boot)** — Latest Spring Boot release
- **[MCP (Model Context Protocol)](https://modelcontextprotocol.io/)** — Open protocol for tool/resource sharing between LLMs and external services
- **[Groq](https://groq.com/)** — Ultra-fast LLM inference (using `llama-3.3-70b-versatile`)
- **Java 21** — Latest LTS with virtual threads, pattern matching, and records
- **Maven** — Multi-module build system

---

## 📂 Project Structure

```
mcp-server-integration-spring-ai/
├── pom.xml                                          # Parent POM
├── .gitignore
├── README.md
│
├── math-mcp-server/                                 # MCP Server — stdio transport
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/zees/mcp/math/
│       │   ├── MathMcpServerApplication.java
│       │   └── MathService.java                     # @McpTool annotated math operations
│       └── resources/application.properties
│
├── weather-mcp-server/                              # MCP Server — streamable HTTP
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/zees/mcp/weather/
│       │   ├── WeatherMcpServerApplication.java
│       │   └── WeatherService.java                  # @McpTool annotated real-time weather lookup
│       └── resources/application.properties
│
└── mcp-client/                                      # MCP Client — connects to both
    ├── pom.xml
    └── src/main/
        ├── java/com/zees/mcp/client/
        │   └── McpClientApplication.java            # ChatClient + CommandLineRunner
        └── resources/application.properties
```

---

## ⚙️ Prerequisites

- **Java 21** or higher
- **Maven 3.9+**
- **Groq API Key** — Get one free at [console.groq.com](https://console.groq.com/)
- *(Optional)* **OpenWeatherMap API Key** — If you wish to use OpenWeatherMap instead of default free `wttr.in` live weather lookups.

---

## 🚀 Setup & Run

### 1. Clone the Repository

```bash
git clone https://github.com/zees007/mcp-server-and-client-configuration-spring-ai.git
cd mcp-server-and-client-configuration-spring-ai
```

### 2. Set Environment Variables

Set your Groq API key (and optionally OpenWeatherMap API key):

- **Windows (PowerShell):**
  ```powershell
  $env:GROQ_API_KEY="your_groq_api_key_here"
  # Optional:
  # $env:OPENWEATHER_API_KEY="your_openweather_api_key_here"
  ```
- **macOS / Linux:**
  ```bash
  export GROQ_API_KEY=your_groq_api_key_here
  # Optional:
  # export OPENWEATHER_API_KEY=your_openweather_api_key_here
  ```

### 3. Build All Modules

```bash
mvn clean package -DskipTests
```

### 4. Start the Weather Server

The Weather MCP server uses **streamable HTTP** transport, so it must be running before the client connects.

```bash
java -jar weather-mcp-server/target/weather-mcp-server-2.0.0.jar
```

This starts the server at `http://localhost:8081/mcp`.

### 5. Run the Client

In a **new terminal** (with `GROQ_API_KEY` set), run:

```bash
java -jar mcp-client/target/mcp-client-2.0.0.jar
```

The client will:

1. Spawn the **Math MCP Server** as a subprocess (stdio transport — no manual startup needed)
2. Connect to the already-running **Weather MCP Server** over HTTP
3. Discover all available tools from both servers
4. Create a **ChatClient** agent powered by Groq's LLM
5. Execute sample queries and print the results

### Example Output

```
========================================
  MCP Client - Spring AI Demo
========================================

>>> Asking: What is 15 plus 27?
<<< Response: 15 plus 27 is 42.

>>> Asking: What is the weather in Doha?
<<< Response: Real-time weather for Doha: Clear, +28°C (Feels like +30°C), humidity 45%, wind 12km/h

========================================
  Done!
========================================
```

---

## 🔧 MCP Servers in Detail

### Math Server (`math-mcp-server`) — stdio Transport

Runs as a **child process** spawned by the client. Communicates over standard input/output.

```java
@Service
public class MathService {

    @McpTool(description = "Add two numbers")
    public int add(@McpToolParam(description = "First number") int a,
                   @McpToolParam(description = "Second number") int b) {
        return a + b;
    }

    @McpTool(description = "Calculate the square root of a number")
    public double squareRoot(@McpToolParam(description = "The number to calculate square root of") double a) {
        return Math.sqrt(a);
    }
    // ... subtract, multiply, divide, power, modulo
}
```

| Tool         | Description                        | Example                         |
|--------------|------------------------------------|---------------------------------|
| `add`        | Add two numbers                    | `add(15, 27)` → `42`            |
| `subtract`   | Subtract two numbers               | `subtract(10, 4)` → `6`         |
| `multiply`   | Multiply two numbers               | `multiply(3, 7)` → `21`         |
| `divide`     | Divide two numbers                 | `divide(20, 5)` → `4.0`         |
| `power`      | Raise to a power                   | `power(2, 8)` → `256`           |
| `modulo`     | Modulo operation                   | `modulo(10, 3)` → `1`           |
| `squareRoot` | Calculate square root of a number  | `squareRoot(16.0)` → `4.0`      |

### Weather Server (`weather-mcp-server`) — Streamable HTTP Transport

Runs as a **standalone HTTP server** on port `8081`. Must be started separately before the client.

```java
@Service
public class WeatherService {

    @McpTool(description = "Get the real-time current weather for any city in the world")
    public String getWeather(
            @McpToolParam(description = "The name of the city to get real-time weather for") String city) {
        // Option A: OpenWeatherMap (if API key is provided)
        // Option B: Real-time Live Weather via wttr.in (Free, no API key required)
    }
}
```

| Tool          | Description                                             | Example                                                                          |
|---------------|---------------------------------------------------------|----------------------------------------------------------------------------------|
| `getWeather`  | Get real-time current weather for any city in the world | `getWeather("Doha")` → `"Real-time weather for Doha: Clear, +28°C..."` |

> **🌐 Live Weather Integration:** The weather server fetches real-time live data using `wttr.in` without requiring any external registration or API key. If `OPENWEATHER_API_KEY` (or `openweather.api.key`) is provided, it seamlessly switches to fetching data from OpenWeatherMap's REST API.

---

## 🧠 How the Client Works

The client uses Spring AI's auto-configured **MCP Client** to connect to multiple servers. Configuration is done entirely in `application.properties`:

```properties
# Groq via OpenAI-compatible API
spring.ai.openai.api-key=${GROQ_API_KEY}
spring.ai.openai.base-url=https://api.groq.com/openai/v1
spring.ai.openai.chat.options.model=llama-3.3-70b-versatile

# stdio connection → Math Server (spawned automatically)
spring.ai.mcp.client.stdio.connections.math-server.command=java
spring.ai.mcp.client.stdio.connections.math-server.args=-jar,math-mcp-server/target/math-mcp-server-2.0.0.jar

# HTTP connection → Weather Server (must be running)
spring.ai.mcp.client.streamable-http.connections.weather-server.url=http://localhost:8081/mcp
```

The `ChatClient` is then wired with all discovered tools:

```java
@Bean
public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ToolCallbackProvider tools) {
    return chatClientBuilder
            .defaultTools(tools)
            .build();
}
```

---

## 🔄 Python vs Java Comparison

| Aspect          | Python (LangChain)                    | Java (Spring AI)                              |
|-----------------|---------------------------------------|-----------------------------------------------|
| **MCP Server**  | `FastMCP` + `@mcp.tool()`            | Spring Boot + `@McpTool` annotation           |
| **MCP Client**  | `MultiServerMCPClient`                | `spring-ai-starter-mcp-client` auto-config    |
| **Agent**       | `create_react_agent` (LangGraph)      | `ChatClient` with `ToolCallbackProvider`      |
| **LLM**         | `ChatGroq` (direct)                   | OpenAI-compatible API → Groq                  |
| **Config**      | Python dict in code                   | `application.properties` (externalized)       |
| **Transport**   | `stdio` + `streamable-http`          | Same — `stdio` + `streamable-http`            |

> 🐍 Check out the Python version: [mcp-server-and-client-configuration](https://github.com/zees007/mcp-server-and-client-configuration)

---

## 📦 Dependencies

| Module              | Key Dependencies                                                |
|---------------------|-----------------------------------------------------------------|
| `math-mcp-server`   | `spring-ai-starter-mcp-server`                                  |
| `weather-mcp-server`| `spring-ai-starter-mcp-server-webmvc`                           |
| `mcp-client`        | `spring-ai-starter-mcp-client`, `spring-ai-starter-model-openai`|

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).

---

<h1 align="center">❤️ Support & Engagement ❤️</h1>

<p align="center">
If you find this project helpful, please consider supporting it in the following ways:
</p>

⭐ If you find this project helpful, please give it a **star** on [GitHub](https://github.com/zees007/mcp-server-and-client-configuration-spring-ai)!

⭐ If you find this article informative and beneficial, please consider showing your appreciation by giving it a clap 👏👏👏, highlight it and replying on my story. Feel free to share this article with your peers. Your support and knowledge sharing within the developer community are highly valued.

⭐ Please share on social media

⭐ Follow me on: [Medium](https://medium.com/@mhmdzeeshan) || [LinkedIn](https://www.linkedin.com/in/zeeshan-adil-a94b3867/) || [X (Formerly Twitter)](https://x.com/DevZeesCraft)

⭐ Check out my work, projects, and more on my [Linktree](https://linktr.ee/zees007)

⭐ [Check out my other articles on Medium](https://medium.com/@mhmdzeeshan)

⭐ [Subscribe to my newsletter 📧](https://medium.com/@mhmdzeeshan/subscribe), so that you don't miss out on my latest articles.

⭐ If you enjoyed my article, please consider [buying me a coffee ❤️](https://buymeacoffee.com/mhmdzeeshan) and stay tuned to more articles about Java, technologies and AI. 🧑‍💻

---

## 👨‍💻 Author

**Zeeshan**

🌍 Full-stack AI Developer | Python | Java | Spring Boot | Flutter | Agentic AI | RAG | LangChain | Generative AI
