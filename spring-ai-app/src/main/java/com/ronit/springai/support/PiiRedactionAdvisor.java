package com.ronit.springai.support;

import java.util.regex.Pattern;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * Masks emails and phone numbers in the user message before anything later in the chain sees it:
 * later advisors (SimpleLoggerAdvisor), the model, and the trace. The response is passed back unchanged.
 */
public class PiiRedactionAdvisor implements BaseAdvisor {

	/** Lower runs earlier on the way in. SimpleLoggerAdvisor is 0, so this runs before it. */
	public static final int DEFAULT_ORDER = -100;

	// name@domain.tld
	private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

	// 9 to 15 digits, optional leading + or (, up to two spaces, dots, dashes or brackets between digits,
	// e.g. +91 98765 43210, 555-123-4567, (555) 123-4567.
	// 9+ digits so that dates like 2026-12-14 (8 digits) are left alone.
	private static final Pattern PHONE = Pattern.compile("(?<![\\w+(])\\+?\\(?\\d(?:[\\s().-]{0,2}\\d){8,14}(?!\\w)");

	private final int order;

	public PiiRedactionAdvisor() {
		this(DEFAULT_ORDER);
	}

	public PiiRedactionAdvisor(int order) {
		this.order = order;
	}

	@Override
	public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
		Prompt redacted = chatClientRequest.prompt()
				.augmentUserMessage(userMessage -> userMessage.mutate().text(redact(userMessage.getText())).build());
		return chatClientRequest.mutate().prompt(redacted).build();
	}

	@Override
	public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
		return chatClientResponse;
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	static String redact(String text) {
		if (text == null) {
			return null;
		}
		// Emails first, so digits inside an email address are not taken for a phone number.
		String masked = EMAIL.matcher(text).replaceAll("[EMAIL]");
		return PHONE.matcher(masked).replaceAll("[PHONE]");
	}

}
