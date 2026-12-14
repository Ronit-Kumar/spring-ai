package com.ronit.springai.triage;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TriageController {

	private final TriageService triageService;

	public TriageController(TriageService triageService) {
		this.triageService = triageService;
	}

	/** {@code @Valid}: a blank title or description is a 400 before the model is called. */
	@PostMapping("/triage")
	public TicketTriage triage(@Valid @RequestBody TriageRequest request) {
		return triageService.triage(request);
	}

}
