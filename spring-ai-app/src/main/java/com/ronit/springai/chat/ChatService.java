package com.ronit.springai.chat;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ChatService {

	private final ChatClient chatClient;

	private final ChatOptions defaultChatOptions;

	public ChatService(ChatClient chatClient, ChatOptions defaultChatOptions) {
		this.chatClient = chatClient;
		this.defaultChatOptions = defaultChatOptions;
	}

	public String ask(String question, Double temperature, String username) {
		ChatClient.ChatClientRequestSpec request = chatClient.prompt()
				.user(question);
		if (username != null) {
			// Fills <username> in prompts/system.st for this call; the default text stays.
			request = request.system(s -> s.param("username", username));
		}
		if (temperature != null) {
			// Start from the defaults (model etc.) and change only the temperature for this call.
			request = request.options(defaultChatOptions.mutate().temperature(temperature));
		}

		ChatClientResponse response = request.call().chatClientResponse();
		ChatResponse chatResponse = response.chatResponse();

		log.info("ChatClientResponse: {}", response);
		Usage usage = chatResponse.getMetadata().getUsage();
		log.info("model={} temperature={} finishReason={} promptTokens={} completionTokens={} totalTokens={}",
				chatResponse.getMetadata().getModel(),
				temperature == null ? "default" : temperature,
				chatResponse.getResult().getMetadata().getFinishReason(),
				usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens());

		return chatResponse.getResult().getOutput().getText();
	}

}
