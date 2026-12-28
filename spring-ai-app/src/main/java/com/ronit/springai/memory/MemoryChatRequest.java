package com.ronit.springai.memory;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One chat turn. The email is the conversation ID: every message with the same email continues the
 * same stored conversation.
 *
 * @param email   conversation ID. Max 36 characters: Spring AI's built-in table stores
 *                conversation_id as VARCHAR(36), so a longer ID would fail on insert.
 * @param message the user's text
 */
public record MemoryChatRequest(@NotBlank @Email @Size(max = 36) String email,
		@NotBlank @Size(max = 2000) String message) {
}
