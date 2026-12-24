package com.cdac.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record AppointmentStatusRequest(
		@NotBlank(message = "Status is required") String status) {
}
