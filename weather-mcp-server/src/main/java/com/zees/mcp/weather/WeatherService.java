package com.zees.mcp.weather;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * MCP Weather Service exposing real-time weather lookup as a tool.
 *
 * Automatically fetches live weather data using wttr.in (zero API key needed).
 * Optionally supports OpenWeatherMap API if openweather.api.key is configured.
 */
@Service
public class WeatherService {

    private final RestClient restClient;

    @Value("${openweather.api.key:${OPENWEATHER_API_KEY:}}")
    private String openWeatherApiKey;

    public WeatherService() {
        this.restClient = RestClient.create();
    }

    @McpTool(description = "Get the real-time current weather for any city in the world")
    public String getWeather(
            @McpToolParam(description = "The name of the city to get real-time weather for (e.g., Tokyo, London, New York)") String city) {
        System.out.println("Fetching real-time weather for: " + city);

        try {
            // Option A: OpenWeatherMap (if API key is provided)
            if (openWeatherApiKey != null && !openWeatherApiKey.isBlank()) {
                String url = String.format(
                        "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric",
                        city.trim(), openWeatherApiKey);
                return restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(String.class);
            }

            // Option B: Real-time Live Weather via wttr.in (Free, no API key required)
            String cleanCity = city.trim().replace(" ", "+");
            String weatherInfo = restClient.get()
                    .uri("https://wttr.in/" + cleanCity + "?format=%C,+%t+(Feels+like+%f),+humidity+%h,+wind+%w")
                    .retrieve()
                    .body(String.class);

            if (weatherInfo != null && !weatherInfo.isBlank() && !weatherInfo.contains("Unknown location")) {
                return String.format("Real-time weather for %s: %s", city.trim(), weatherInfo.trim());
            }

            return "Unable to find weather for city: " + city;

        } catch (Exception e) {
            System.err.println("Error fetching weather: " + e.getMessage());
            return "Error fetching real-time weather data for " + city + ": " + e.getMessage();
        }
    }
}
