package com.ronit.springai.memory;

/**
 * One stored message, as returned by the history endpoint.
 *
 * @param type USER, ASSISTANT, SYSTEM or TOOL (Spring AI's MessageType)
 * @param text the message text
 */
public record MemoryMessage(String type, String text) {
}
