package com.ronit.springai.triage;

import com.ronit.springai.web.ModelOutputException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;

@Slf4j
@Service
public class TriageService {

	/** Built once: the schema and format instructions never change. The converter is thread-safe. */
	private final BeanOutputConverter<TicketTriage> converter = new BeanOutputConverter<>(TicketTriage.class);

	private final ChatClient chatClient;

	private final Resource userTemplate;

	public TriageService(@Qualifier("triageChatClient") ChatClient chatClient,
			@Value("classpath:prompts/triage-user.st") Resource userTemplate) {
		this.chatClient = chatClient;
		this.userTemplate = userTemplate;
	}

	public TicketTriage triage(TriageRequest ticket) {
		TicketTriage triage;
		try {
			triage = chatClient.prompt()
					// The template's <title> and <description> are filled by the shared <> renderer.
					.user(u -> u.text(userTemplate)
							.param("title", ticket.title())
							.param("description", ticket.description()))
					.call()
					// Schema in the prompt + validation and up to 3 retries + parsing into the record.
					.entity(converter, spec -> spec.validateSchema());
		}
		catch (JacksonException e) {
			// Still not valid JSON / bad enum value after every retry.
			throw new ModelOutputException("Reply is not a valid TicketTriage", e);
		}

		// Jackson fills a missing field with null instead of failing, so check the required ones ourselves.
		if (triage == null || triage.severity() == null || triage.component() == null
				|| triage.summary() == null || triage.summary().isBlank() || triage.suggestedOwner() == null) {
			throw new ModelOutputException("Reply is missing required fields: " + triage, null);
		}

		log.info("Triage: {}", triage);
		return triage;
	}

}
