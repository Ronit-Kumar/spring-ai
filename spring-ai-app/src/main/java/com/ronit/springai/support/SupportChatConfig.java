package com.ronit.springai.support;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.template.TemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class SupportChatConfig {

	/**
	 * The ChatClient for customer support. ChatClient.Builder is a prototype bean: this is a fresh builder,
	 * so nothing set here leaks into chatClient or triageChatClient.
	 * Advisors run by order, lowest first on the way in: PiiRedactionAdvisor (-100) masks emails and phones,
	 * then SimpleLoggerAdvisor (0) logs the already-masked request and the response at DEBUG.
	 */
	@Bean
	ChatClient supportChatClient(ChatClient.Builder builder, ChatOptions defaultChatOptions,
			TemplateRenderer promptTemplateRenderer,
			@Value("classpath:prompts/support-system.st") Resource systemPrompt) {
		return builder
				.defaultTemplateRenderer(promptTemplateRenderer)
				.defaultSystem(systemPrompt)
				.defaultOptions(defaultChatOptions.mutate())
				.defaultAdvisors(new PiiRedactionAdvisor(), new SimpleLoggerAdvisor())
				.build();
	}

}
