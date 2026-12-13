package com.ronit.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class ChatClientConfig {

	static final String DEFAULT_MODEL = "gpt-4.1-mini";

	/** Used for the {@code <username>} variable when a request does not send one. */
	public static final String DEFAULT_USERNAME = "developer";

	/**
	 * Default options, one source for the ChatClient defaults and for per-call overrides.
	 * Per-call {@code .options(...)} replaces the defaults for that call (no merge), so a per-call
	 * builder must start from these via {@code mutate()}.
	 */
	@Bean
	ChatOptions defaultChatOptions() {
		return OpenAiChatOptions.builder().model(DEFAULT_MODEL).build();
	}

	@Bean
	ChatClient chatClient(ChatClient.Builder builder, ChatOptions defaultChatOptions,
			@Value("classpath:prompts/system.st") Resource systemPrompt) {
		return builder
				// Variables are written <name> instead of the default {name}, so JSON or code with
				// curly braces can sit in a template without being read as a variable.
				.defaultTemplateRenderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>').build())
				// A default value for <username>: a per-call .system(s -> s.param(...)) overrides it.
				.defaultSystem(s -> s.text(systemPrompt).param("username", DEFAULT_USERNAME))
				.defaultOptions(defaultChatOptions.mutate())
				.build();
	}

}
