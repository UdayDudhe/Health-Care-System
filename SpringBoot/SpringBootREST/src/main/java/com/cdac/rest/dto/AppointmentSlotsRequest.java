package com.cdac.rest.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

public record AppointmentSlotsRequest(
		@NotEmpty(message = "At least one time slot is required") List<@NotBlank String> selectedSlots,
		Integer loginId,
		@NotBlank(message = "Date is required")
		@Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date must use YYYY-MM-DD format")
		String date) {
}
