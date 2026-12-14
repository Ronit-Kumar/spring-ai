package com.ronit.springai.triage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The JSON body of POST /triage. Validated before the model is ever called. */
public record TriageRequest(
		@NotBlank @Size(max = 200) String title,
		@NotBlank @Size(max = 4000) String description) {
}
