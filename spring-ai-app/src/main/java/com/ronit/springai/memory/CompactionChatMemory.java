package com.ronit.springai.memory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.util.Assert;

/**
 * ChatMemory that stores messages in Postgres (through the repository) and keeps each conversation
 * short by compacting old messages into a summary, stored as the conversation's only SystemMessage.
 * Built like Spring AI's MessageWindowChatMemory: private constructor, {@link #builder()}.
 * Settings rule: messagesToCompact &lt; thresholdMessages &lt; maxMessages.
 */
@Slf4j
public final class CompactionChatMemory implements ChatMemory {

	/**
	 * Upper bound for the settings: thresholdMessages must stay below it. Not enforced on the stored
	 * messages (if compaction fails, the request fails). Same default as MessageWindowChatMemory.
	 */
	public static final int DEFAULT_MAX_MESSAGES = 20;

	/** Message count at which compaction starts. */
	public static final int DEFAULT_THRESHOLD_MESSAGES = 16;

	/** How many of the oldest messages one compaction summarizes. */
	public static final int DEFAULT_MESSAGES_TO_COMPACT = 10;

	/** Starts the stored summary, so the answering model reads it as background, not as instructions. */
	static final String SUMMARY_PREFIX = "Summary of the earlier conversation: ";

	private final JdbcChatMemoryRepository chatMemoryRepository;

	private final CompactionService compactionService;

	private final int maxMessages;

	private final int thresholdMessages;

	private final int messagesToCompact;

	private CompactionChatMemory(JdbcChatMemoryRepository chatMemoryRepository,
			CompactionService compactionService, int maxMessages, int thresholdMessages, int messagesToCompact) {
		Assert.notNull(chatMemoryRepository, "chatMemoryRepository cannot be null");
		Assert.notNull(compactionService, "compactionService cannot be null");
		Assert.isTrue(maxMessages > 0, "maxMessages must be greater than 0");
		Assert.isTrue(thresholdMessages > 0, "thresholdMessages must be greater than 0");
		Assert.isTrue(messagesToCompact > 0, "messagesToCompact must be greater than 0");
		Assert.isTrue(thresholdMessages < maxMessages, "thresholdMessages must be less than maxMessages");
		Assert.isTrue(messagesToCompact < thresholdMessages, "messagesToCompact must be less than thresholdMessages");
		this.chatMemoryRepository = chatMemoryRepository;
		this.compactionService = compactionService;
		this.maxMessages = maxMessages;
		this.thresholdMessages = thresholdMessages;
		this.messagesToCompact = messagesToCompact;
	}

	/**
	 * Appends the new messages, then compacts if the conversation (summary included) reached the threshold:
	 * the oldest messagesToCompact dialogue messages, extended to the next USER message so no turn is split,
	 * are summarized together with the old summary. Stored result: [new summary, rest of the dialogue].
	 * Assumes the only SystemMessage in memory is our summary (the advisor never stores system prompts).
	 */
	@Override
	public void add(String conversationId, List<Message> messages) {
		Assert.hasText(conversationId, "conversationId cannot be null or empty");
		Assert.notNull(messages, "messages cannot be null");
		Assert.noNullElements(messages, "messages cannot contain null elements");

		// 1. Stored conversation + new messages: add first, compact after.
		List<Message> all = new ArrayList<>(this.chatMemoryRepository.findByConversationId(conversationId));
		all.addAll(messages);

		// 2-3. Below the threshold: save as is. saveAll replaces the conversation's rows, so the full list goes.
		if (all.size() < this.thresholdMessages) {
			this.chatMemoryRepository.saveAll(conversationId, all);
			return;
		}

		// Compaction. The earlier summary, if any, and the dialogue without it.
		Optional<Message> earlierSummary = all.stream().filter(SystemMessage.class::isInstance).findFirst();
		List<Message> dialogue = all.stream().filter(m -> !(m instanceof SystemMessage)).toList();

		// Cut after messagesToCompact messages, then move forward to the next USER message: a turn is never
		// split. With messagesToCompact < thresholdMessages the dialogue is always longer than the cut.
		int cut = Math.min(this.messagesToCompact, dialogue.size());
		while (cut < dialogue.size() && !(dialogue.get(cut) instanceof UserMessage)) {
			cut++;
		}

		// The old summary goes first, so the new summary merges it (summarize-system.st says so).
		List<Message> toCompact = new ArrayList<>();
		earlierSummary.ifPresent(toCompact::add);
		toCompact.addAll(dialogue.subList(0, cut));

		String summary = this.compactionService.compact(toCompact);

		// [new summary, rest of the dialogue (starts with a USER message)]
		List<Message> compacted = new ArrayList<>();
		compacted.add(new SystemMessage(SUMMARY_PREFIX + summary));
		compacted.addAll(dialogue.subList(cut, dialogue.size()));
		this.chatMemoryRepository.saveAll(conversationId, compacted);

		log.info("compaction: conversation={} before={} compacted={} after={}", conversationId, all.size(),
				toCompact.size(), compacted.size());
	}

	/** The conversation as stored, in order (ORDER BY sequence_id); empty if there is none. */
	@Override
	public List<Message> get(String conversationId) {
		Assert.hasText(conversationId, "conversationId cannot be null or empty");
		return this.chatMemoryRepository.findByConversationId(conversationId);
	}

	/** Deletes every stored message of the conversation, summary included. */
	@Override
	public void clear(String conversationId) {
		Assert.hasText(conversationId, "conversationId cannot be null or empty");
		this.chatMemoryRepository.deleteByConversationId(conversationId);
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {

		// No default repository (MessageWindowChatMemory defaults to in-memory): this class is for JDBC.
		private JdbcChatMemoryRepository chatMemoryRepository;

		// No default: summarizing needs a model (ModelCompactionService: local model, OpenAI as fallback).
		private CompactionService compactionService;

		private int maxMessages = DEFAULT_MAX_MESSAGES;

		private int thresholdMessages = DEFAULT_THRESHOLD_MESSAGES;

		private int messagesToCompact = DEFAULT_MESSAGES_TO_COMPACT;

		private Builder() {
		}

		public Builder chatMemoryRepository(JdbcChatMemoryRepository chatMemoryRepository) {
			this.chatMemoryRepository = chatMemoryRepository;
			return this;
		}

		public Builder compactionService(CompactionService compactionService) {
			this.compactionService = compactionService;
			return this;
		}

		public Builder maxMessages(int maxMessages) {
			this.maxMessages = maxMessages;
			return this;
		}

		public Builder thresholdMessages(int thresholdMessages) {
			this.thresholdMessages = thresholdMessages;
			return this;
		}

		public Builder messagesToCompact(int messagesToCompact) {
			this.messagesToCompact = messagesToCompact;
			return this;
		}

		public CompactionChatMemory build() {
			return new CompactionChatMemory(this.chatMemoryRepository, this.compactionService, this.maxMessages,
					this.thresholdMessages, this.messagesToCompact);
		}

	}

}
