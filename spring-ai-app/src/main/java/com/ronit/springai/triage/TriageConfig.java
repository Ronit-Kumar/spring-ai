package com.ronit.springai.triage;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.template.TemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class TriageConfig {

	/**
	 * A second ChatClient, only for triage. The default one has a Spring-only system prompt that
	 * would refuse tickets. ChatClient.Builder is a prototype bean, so this builder is a fresh one
	 * and nothing here leaks into the default client.
	 */
	@Bean
	ChatClient triageChatClient(ChatClient.Builder builder, ChatOptions defaultChatOptions,
			TemplateRenderer promptTemplateRenderer,
			@Value("classpath:prompts/triage-system.st") Resource systemPrompt) {
		return builder
				.defaultTemplateRenderer(promptTemplateRenderer)
				.defaultSystem(systemPrompt)
				// Classification, not creative writing: temperature 0 makes the same ticket give the same answer
				// as far as the model allows.
				.defaultOptions(defaultChatOptions.mutate().temperature(0.0))
				.build();
	}

}
