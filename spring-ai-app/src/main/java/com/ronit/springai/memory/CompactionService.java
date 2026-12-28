package com.ronit.springai.memory;

import java.util.List;

import org.springframework.ai.chat.messages.Message;

/**
 * Compresses chat messages into one summary. CompactionChatMemory depends on this interface only, so
 * the way of summarizing (which model, which prompt) can change without touching the memory.
 */
public interface CompactionService {

	/**
	 * @param messages messages to compress, oldest first; may start with an earlier summary, which is
	 *                 merged into the new one
	 * @return the summary text
	 */
	String compact(List<Message> messages);

}
