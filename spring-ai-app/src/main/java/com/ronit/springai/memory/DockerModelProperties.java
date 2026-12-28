package com.ronit.springai.memory;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for the local model on Docker Model Runner ({@code app.docker-model.*} in application.yml).
 * Our own prefix: {@code spring.ai.openai.*} already belongs to the real OpenAI model.
 *
 * @param baseUrl     Docker Model Runner's OpenAI-compatible endpoint, e.g. http://localhost:12434/engines/v1
 * @param model       model name as Docker Model Runner knows it, e.g. ai/llama3.2
 * @param temperature sampling temperature for the summarizer (low: a summary should be faithful)
 * @param timeout     how long one call may take before it fails (then compaction falls back to OpenAI)
 * @param maxRetries  extra attempts after a failed call (the OpenAI SDK default is 3)
 */
@ConfigurationProperties("app.docker-model")
public record DockerModelProperties(String baseUrl, String model, Double temperature, Duration timeout,
		Integer maxRetries) {
}
