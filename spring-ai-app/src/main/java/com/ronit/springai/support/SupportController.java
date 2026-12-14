package com.ronit.springai.support;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SupportController {

	private final SupportService supportService;

	public SupportController(SupportService supportService) {
		this.supportService = supportService;
	}

	/** {@code @Valid}: a blank or too-long message is a 400 before the model is called. */
	@PostMapping("/support")
	public SupportReply support(@Valid @RequestBody SupportRequest request) {
		return supportService.reply(request);
	}

}
