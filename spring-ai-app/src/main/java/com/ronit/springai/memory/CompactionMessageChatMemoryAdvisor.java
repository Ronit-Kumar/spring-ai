package com.ronit.springai.memory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.util.StringUtils;
import org.springframework.util.Assert;
import reactor.core.scheduler.Scheduler;

/**
 * Advisor that loads the conversation's history from ChatMemory into the prompt (before) and saves the
 * new messages back (after). Storing, trimming and compacting are the ChatMemory's job; this class only
 * moves messages between the prompt and the memory.
 * Call only: with .stream(), BaseAdvisor runs after() on the last chunk alone, so a partial reply would
 * be stored (Spring's MessageChatMemoryAdvisor overrides adviseStream to aggregate chunks first).
 * Built like Spring AI's MessageChatMemoryAdvisor: private constructor, {@link #builder(ChatMemory)}.
 */
public final class CompactionMessageChatMemoryAdvisor implements BaseAdvisor {

	private final ChatMemory chatMemory;

	private final int order;

	private final Scheduler scheduler;

	private CompactionMessageChatMemoryAdvisor(ChatMemory chatMemory, int order, Scheduler scheduler) {
		Assert.notNull(chatMemory, "chatMemory cannot be null");
		Assert.notNull(scheduler, "scheduler cannot be null");
		this.chatMemory = chatMemory;
		this.order = order;
		this.scheduler = scheduler;
	}

	/**
	 * 1. conversation ID from the advisor context
	 * 2. store the current user message (the memory may compact here, with the new message included)
	 * 3. load the whole conversation (it already ends with the current user message)
	 * 4. replace the prompt's messages: prompt system message(s), memory system messages (summary),
	 *    then the memory's dialogue
	 */
	@Override
	public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
		String conversationId = getConversationId(chatClientRequest.context());
		Prompt prompt = chatClientRequest.prompt();

		// 2. Only the user's message is stored: never the prompt's system message (system.st),
		// which the ChatClient adds again on every call. getUserMessage() returns an empty
		// UserMessage when there is none, so check the text before storing.
		UserMessage currentUserMessage = prompt.getUserMessage();
		if (StringUtils.hasText(currentUserMessage.getText())) {
			this.chatMemory.add(conversationId, currentUserMessage);
		}

		// 3.
		List<Message> memoryMessages = this.chatMemory.get(conversationId);

		// Nothing came back (e.g. memory not implemented yet, or nothing stored): keep the prompt as it
		// is, so the current question still reaches the model.
		if (memoryMessages.isEmpty()) {
			return chatClientRequest;
		}

		// 4. Not "memory + prompt": memory already holds the current user message, so the prompt's copy
		// would appear twice. (Matching them with equals() fails: a loaded message carries a timestamp
		// in its metadata, the prompt's does not.)
		// System messages from memory are collected wherever they are, so the order is right even if a
		// summary is not stored first.
		List<Message> messages = new ArrayList<>(prompt.getSystemMessages());
		memoryMessages.stream().filter(SystemMessage.class::isInstance).forEach(messages::add);
		memoryMessages.stream().filter(m -> !(m instanceof SystemMessage)).forEach(messages::add);

		// Mutate keeps the options (model, temperature) and the context; only the messages change.
		return chatClientRequest.mutate()
				.prompt(prompt.mutate().messages(messages).build())
				.build();
	}

	/**
	 * Stores the model's reply. Runs once per call with the final answer: this advisor sits outside
	 * the ToolCallingAdvisor, so tool-call rounds never get here.
	 */
	@Override
	public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
		ChatResponse chatResponse = chatClientResponse.chatResponse();
		if (chatResponse == null) {
			return chatClientResponse;
		}

		// One generation per call with default options; store each, as Spring's advisor does.
		List<Message> assistantMessages = chatResponse.getResults().stream()
				.map(generation -> (Message) generation.getOutput())
				.toList();
		if (!assistantMessages.isEmpty()) {
			// The context travels from request to response, so the ID is read the same way.
			this.chatMemory.add(getConversationId(chatClientResponse.context()), assistantMessages);
		}
		return chatClientResponse;
	}

	/** The caller sets it per call: .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id)). */
	private static String getConversationId(Map<String, ?> context) {
		Object conversationId = context.get(ChatMemory.CONVERSATION_ID);
		Assert.state(conversationId instanceof String id && StringUtils.hasText(id),
				"No conversation ID: set advisor param '" + ChatMemory.CONVERSATION_ID + "' on the request");
		return (String) conversationId;
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	/** Where before() runs for streaming calls (adviseStream); unused by plain call(). */
	@Override
	public Scheduler getScheduler() {
		return this.scheduler;
	}

	public static Builder builder(ChatMemory chatMemory) {
		return new Builder(chatMemory);
	}

	public static final class Builder {

		/**
		 * Default HIGHEST_PRECEDENCE + 200, same as MessageChatMemoryAdvisor: outside the
		 * ToolCallingAdvisor (+300), so tool-call rounds never reach memory.
		 */
		private int order = Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER;

		private Scheduler scheduler = BaseAdvisor.DEFAULT_SCHEDULER;

		private final ChatMemory chatMemory;

		private Builder(ChatMemory chatMemory) {
			this.chatMemory = chatMemory;
		}

		public Builder order(int order) {
			this.order = order;
			return this;
		}

		public Builder scheduler(Scheduler scheduler) {
			this.scheduler = scheduler;
			return this;
		}

		public CompactionMessageChatMemoryAdvisor build() {
			return new CompactionMessageChatMemoryAdvisor(this.chatMemory, this.order, this.scheduler);
		}

	}

}
