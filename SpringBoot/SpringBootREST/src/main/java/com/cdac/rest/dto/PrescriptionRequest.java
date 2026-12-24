package com.cdac.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionRequest(
		@NotNull(message = "Prescription text is required")
		@Size(max = 2000, message = "Prescription cannot exceed 2000 characters")
		String prescription) {
}
