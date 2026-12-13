package com.ronit.springai.chat;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AskController {

	private final ChatService chatService;

	public AskController(ChatService chatService) {
		this.chatService = chatService;
	}

	@GetMapping("/ask")
	public String ask(@RequestParam @NotBlank @Size(max = 2000) String q,
			@RequestParam(required = false) @DecimalMin("0.0") @DecimalMax("2.0") Double temperature,
			@RequestParam(required = false) @Size(max = 50) String username) {
		return chatService.ask(q, temperature, username);
	}

}
