package com.ronit.springai.support;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The JSON body of POST /support: one customer message. Validated before the model is called. */
public record SupportRequest(@NotBlank @Size(max = 2000) String message) {
}
