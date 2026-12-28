package com.ronit.springai.memory;

import java.util.List;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

/**
 * CompactionService that summarizes with a model: first the local model on Docker Model Runner
 * (dockerChatClient), and if that fails, OpenAI (openAiSummaryChatClient). If both fail, it throws: the
 * chat request fails loudly. Both clients use the same system prompt, prompts/summarize-system.st.
 * It only summarizes: which messages to compact, and how the summary is stored, is the memory's job.
 */
@Slf4j
@Service
public class ModelCompactionService implements CompactionService {

	private final ChatClient dockerChatClient;

	private final ChatClient openAiSummaryChatClient;

	public ModelCompactionService(@Qualifier("dockerChatClient") ChatClient dockerChatClient,
			@Qualifier("openAiSummaryChatClient") ChatClient openAiSummaryChatClient) {
		this.dockerChatClient = dockerChatClient;
		this.openAiSummaryChatClient = openAiSummaryChatClient;
	}

	@Override
	public String compact(List<Message> messages) {
		Assert.notEmpty(messages, "messages to compact cannot be empty");
		String transcript = toTranscript(messages);

		try {
			return summarize(dockerChatClient, transcript, messages.size());
		}
		catch (RuntimeException dockerFailure) {
			// Model Runner down, model not pulled, timeout, or an empty summary: try OpenAI.
			log.warn("compaction: local model failed ({}), falling back to OpenAI", dockerFailure.toString());
			try {
				return summarize(openAiSummaryChatClient, transcript, messages.size());
			}
			catch (RuntimeException openAiFailure) {
				// Both failed: fail loudly, keeping both causes in the stack trace.
				openAiFailure.addSuppressed(dockerFailure);
				throw new IllegalStateException("compaction failed on the local model and on OpenAI", openAiFailure);
			}
		}
	}

	private static String summarize(ChatClient chatClient, String transcript, int messageCount) {
		ChatResponse response = chatClient.prompt()
				.user(transcript)
				.call()
				.chatResponse();

		Usage usage = response.getMetadata().getUsage();
		log.info("compaction: model={} messages={} promptTokens={} completionTokens={}",
				response.getMetadata().getModel(), messageCount, usage.getPromptTokens(),
				usage.getCompletionTokens());

		String summary = response.getResult().getOutput().getText();
		Assert.hasText(summary, "the model returned an empty summary");
		return summary.strip();
	}

	/**
	 * One line per message, e.g. "USER: hi". The model gets the history as plain text in one user
	 * message, so it summarizes the conversation instead of continuing it.
	 * Safe for the "<...>" template renderer: user text is only rendered when params are set, and none are.
	 */
	private static String toTranscript(List<Message> messages) {
		return messages.stream()
				.map(m -> m.getMessageType().name() + ": " + m.getText())
				.collect(Collectors.joining("\n"));
	}

}
