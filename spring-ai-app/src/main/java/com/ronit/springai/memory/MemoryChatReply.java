package com.ronit.springai.memory;

/**
 * @param conversationId the email the reply belongs to
 * @param reply          the model's answer
 */
public record MemoryChatReply(String conversationId, String reply) {
}
