package com.ronit.springai.memory;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.template.TemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
@EnableConfigurationProperties(DockerModelProperties.class)
public class MemoryChatConfig {

	/**
	 * Default options for the Docker model: which model and which temperature. The counterpart of
	 * ChatClientConfig#defaultChatOptions for the OpenAI clients. Inject it as {@code dockerChatOptions}:
	 * there are now two ChatOptions beans, and Spring picks between them by parameter name.
	 */
	@Bean
	OpenAiChatOptions dockerChatOptions(DockerModelProperties properties) {
		return OpenAiChatOptions.builder()
				.model(properties.model())
				.temperature(properties.temperature())
				.build();
	}

	/**
	 * ChatClient for the local model on Docker Model Runner, used only for summarizing.
	 * Docker Model Runner speaks the OpenAI API, so an OpenAiChatModel can talk to it, but not the
	 * auto-configured one: that one is bound to spring.ai.openai.* (api.openai.com and our key).
	 * So we build a second OpenAiChatModel here, pointed at Docker Model Runner.
	 * The model is deliberately NOT a bean: a second ChatModel bean would make the auto-configured
	 * ChatClient.Builder ambiguous, and an OpenAiChatModel bean would replace the auto-configured one.
	 */
	@Bean
	ChatClient dockerChatClient(DockerModelProperties properties, OpenAiChatOptions dockerChatOptions,
			TemplateRenderer promptTemplateRenderer, ObservationRegistry observationRegistry,
			@Value("classpath:prompts/summarize-system.st") Resource summarizePrompt) {
		OpenAiChatModel dockerChatModel = OpenAiChatModel.builder()
				.options(dockerChatOptions.mutate()
						.baseUrl(properties.baseUrl())
						// Empty key = no-auth mode. null would fall back to the OPENAI_API_KEY env var
						// and send the real OpenAI key to Docker Model Runner.
						.apiKey("")
						// Fail fast: the SDK default (60 s, 3 retries) could keep the user waiting minutes
						// before ModelCompactionService falls back to OpenAI.
						.timeout(properties.timeout())
						.maxRetries(properties.maxRetries())
						.build())
				// Hand-built, so no auto-configuration passes the registry: without it, no spans
				// for this model (chat + HTTP POST) in Jaeger.
				.observationRegistry(observationRegistry)
				.build();

		// ChatClient.builder(model) alone would use ObservationRegistry.NOOP: pass the registry for the
		// chat_client and advisor spans. The two nulls = default span naming (observation conventions).
		return ChatClient.builder(dockerChatModel, observationRegistry, null, null)
				.defaultTemplateRenderer(promptTemplateRenderer)
				.defaultSystem(summarizePrompt)
				.defaultOptions(dockerChatOptions.mutate())
				.build();
	}

	/**
	 * Our ChatMemory. Spring AI's auto-configured chatMemory bean (MessageWindowChatMemory, 20 messages)
	 * is @ConditionalOnMissingBean, so this one replaces it. The repository is the auto-configured
	 * JdbcChatMemoryRepository (table SPRING_AI_CHAT_MEMORY in Postgres).
	 */
	/**
	 * Fallback summarizer for ModelCompactionService: the auto-configured OpenAI model (the injected
	 * ChatClient.Builder is a fresh one per injection point, with the observation registry already set)
	 * with the same summarize prompt as dockerChatClient and the app's default OpenAI options.
	 */
	@Bean
	ChatClient openAiSummaryChatClient(ChatClient.Builder builder, ChatOptions defaultChatOptions,
			TemplateRenderer promptTemplateRenderer,
			@Value("classpath:prompts/summarize-system.st") Resource summarizePrompt) {
		return builder
				.defaultTemplateRenderer(promptTemplateRenderer)
				.defaultSystem(summarizePrompt)
				.defaultOptions(defaultChatOptions.mutate())
				.build();
	}

	@Bean
	ChatMemory compactionChatMemory(JdbcChatMemoryRepository chatMemoryRepository,
			CompactionService compactionService) {
		return CompactionChatMemory.builder()
				.chatMemoryRepository(chatMemoryRepository)
				.compactionService(compactionService)
				.maxMessages(CompactionChatMemory.DEFAULT_MAX_MESSAGES)
				.thresholdMessages(CompactionChatMemory.DEFAULT_THRESHOLD_MESSAGES)
				.messagesToCompact(CompactionChatMemory.DEFAULT_MESSAGES_TO_COMPACT)
				.build();
	}

	/** The memory advisor, at its default order (HIGHEST_PRECEDENCE + 200). */
	@Bean
	CompactionMessageChatMemoryAdvisor compactionMessageChatMemoryAdvisor(ChatMemory chatMemory) {
		return CompactionMessageChatMemoryAdvisor.builder(chatMemory).build();
	}

	/**
	 * ChatClient with memory: a copy of the @Primary chatClient (OpenAI model, system.st, options, template
	 * renderer, observation registry) plus our memory advisor and the logger. mutate() returns a new
	 * builder, so the original chatClient is not changed.
	 */
	@Bean
	ChatClient memoryChatClient(ChatClient chatClient,
			CompactionMessageChatMemoryAdvisor compactionMessageChatMemoryAdvisor) {
		return chatClient.mutate()
				.defaultAdvisors(compactionMessageChatMemoryAdvisor, new SimpleLoggerAdvisor())
				.build();
	}

}
