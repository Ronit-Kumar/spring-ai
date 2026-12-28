package com.ronit.springai.memory;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Chat with memory: sends a turn through memoryChatClient (whose advisor loads and saves history), and
 * reads or clears a stored conversation directly through ChatMemory.
 */
@Slf4j
@Service
public class MemoryChatService {

	private final ChatClient memoryChatClient;

	private final ChatMemory chatMemory;

	public MemoryChatService(@Qualifier("memoryChatClient") ChatClient memoryChatClient, ChatMemory chatMemory) {
		this.memoryChatClient = memoryChatClient;
		this.chatMemory = chatMemory;
	}

	public MemoryChatReply chat(MemoryChatRequest request) {
		ChatResponse response = memoryChatClient.prompt()
				.user(request.message())
				// Advisor context: the memory advisor reads the conversation ID from this key.
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, request.email()))
				.call()
				.chatResponse();

		Usage usage = response.getMetadata().getUsage();
		log.info("memory chat: conversation={} model={} promptTokens={} completionTokens={}", request.email(),
				response.getMetadata().getModel(), usage.getPromptTokens(), usage.getCompletionTokens());

		return new MemoryChatReply(request.email(), response.getResult().getOutput().getText());
	}

	/** What the memory holds for this conversation right now (after any compaction). */
	public List<MemoryMessage> history(String email) {
		return chatMemory.get(email).stream()
				.map(m -> new MemoryMessage(m.getMessageType().name(), m.getText()))
				.toList();
	}

	public void clear(String email) {
		chatMemory.clear(email);
	}

}
