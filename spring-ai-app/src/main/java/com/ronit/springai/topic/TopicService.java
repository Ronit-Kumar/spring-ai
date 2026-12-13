package com.ronit.springai.topic;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TopicService {

	private final ChatClient chatClient;

	public TopicService(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	public SpringTopicSummary explain(String question, String username) {
		// The converter does three jobs: builds the JSON schema from the record, gives the format
		// instructions appended to the user message, and parses the reply into the record.
		BeanOutputConverter<SpringTopicSummary> converter = new BeanOutputConverter<>(SpringTopicSummary.class);

		ChatClient.ChatClientRequestSpec request = chatClient.prompt().user(question);
		if (username != null) {
			request = request.system(s -> s.param("username", username));
		}

		// validateSchema() adds a StructuredOutputValidationAdvisor for this call only: it checks the
		// reply against converter.getJsonSchema() and, on failure, re-calls the model with the error
		// appended to the user message (up to 3 extra attempts).
		SpringTopicSummary summary = request.call().entity(converter, spec -> spec.validateSchema());
		log.info("Structured output: {}", summary);
		return summary;
	}

}
