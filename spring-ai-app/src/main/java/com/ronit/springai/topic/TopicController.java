package com.ronit.springai.topic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TopicController {

	private final TopicService topicService;

	public TopicController(TopicService topicService) {
		this.topicService = topicService;
	}

	@GetMapping("/explain")
	public SpringTopicSummary explain(@RequestParam @NotBlank @Size(max = 2000) String q,
			@RequestParam(required = false) @Size(max = 50) String username) {
		return topicService.explain(q, username);
	}

}
