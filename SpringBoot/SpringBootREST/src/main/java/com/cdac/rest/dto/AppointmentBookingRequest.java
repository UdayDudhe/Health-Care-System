package com.cdac.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AppointmentBookingRequest(
		@NotNull(message = "Doctor ID is required") Integer doctorId,
		Integer patientId,
		@NotBlank(message = "Appointment date is required")
		@Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Appointment date must use YYYY-MM-DD format")
		String appointmentDate,
		@NotBlank(message = "Appointment time is required")
		@Size(max = 20)
		String appointmentTime,
		@Size(max = 1000)
		String notes) {
}
