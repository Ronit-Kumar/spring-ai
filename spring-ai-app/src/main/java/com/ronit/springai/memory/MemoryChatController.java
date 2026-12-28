package com.ronit.springai.memory;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST   /memory-chat                       one chat turn, body {"email": ..., "message": ...}
 * GET    /memory-chat/history?email=...     the stored messages of that conversation
 * DELETE /memory-chat/history?email=...     forget that conversation
 * The email is a query parameter, not a path segment, so its dots and "@" need no special handling.
 * Constraints on @RequestParam are checked by Spring MVC's built-in method validation (400 on failure).
 */
@RestController
@RequestMapping("/memory-chat")
public class MemoryChatController {

	private final MemoryChatService memoryChatService;

	public MemoryChatController(MemoryChatService memoryChatService) {
		this.memoryChatService = memoryChatService;
	}

	@PostMapping
	public MemoryChatReply chat(@Valid @RequestBody MemoryChatRequest request) {
		return memoryChatService.chat(request);
	}

	@GetMapping("/history")
	public List<MemoryMessage> history(@RequestParam @NotBlank @Email @Size(max = 36) String email) {
		return memoryChatService.history(email);
	}

	@DeleteMapping("/history")
	public ResponseEntity<Void> clear(@RequestParam @NotBlank @Email @Size(max = 36) String email) {
		memoryChatService.clear(email);
		return ResponseEntity.noContent().build();
	}

}
