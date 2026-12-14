package com.ronit.springai.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SupportService {

	private final ChatClient chatClient;

	public SupportService(@Qualifier("supportChatClient") ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	public SupportReply reply(SupportRequest request) {
		// The customer's text goes in as the user message, unchanged. Once the advisors are added
		// (tasks 13-15), they see and may change this message before it reaches the model.
		ChatResponse response = chatClient.prompt()
				.user(request.message())
				.call()
				.chatResponse();

		Usage usage = response.getMetadata().getUsage();
		log.info("support reply: model={} promptTokens={} completionTokens={}",
				response.getMetadata().getModel(), usage.getPromptTokens(), usage.getCompletionTokens());

		return new SupportReply(response.getResult().getOutput().getText());
	}

}
