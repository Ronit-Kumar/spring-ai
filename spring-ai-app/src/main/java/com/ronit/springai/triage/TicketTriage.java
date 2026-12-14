package com.ronit.springai.triage;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * The record the model must return. BeanOutputConverter turns it into a JSON schema: all four fields
 * are required, the enums limit the allowed values, and each description guides the model.
 */
public record TicketTriage(
		@JsonPropertyDescription("How urgent the ticket is") Severity severity,
		@JsonPropertyDescription("The part of the system affected; UNKNOWN if the ticket does not say") Component component,
		@JsonPropertyDescription("One sentence, at most 25 words, describing the problem in English") String summary,
		@JsonPropertyDescription("The team that should handle it; UNASSIGNED if unclear") Team suggestedOwner) {
}
