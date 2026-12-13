package com.ronit.springai.topic;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * The shape we expect from the model. BeanOutputConverter turns it into a JSON schema:
 * every field is required unless marked {@code @JsonProperty(required = false)}, and
 * {@code @JsonPropertyDescription} becomes the field's "description" in the schema.
 */
public record SpringTopicSummary(
		@JsonPropertyDescription("The Spring topic, in a few words") String topic,
		@JsonPropertyDescription("Two or three sentences explaining the topic") String summary,
		Difficulty difficulty,
		@JsonPropertyDescription("Annotations most relevant to the topic, e.g. @Bean") List<String> keyAnnotations,
		@JsonProperty(required = false) @JsonPropertyDescription("Spring Boot starters that bring the topic in, if any")
		List<String> relatedStarters) {
}
