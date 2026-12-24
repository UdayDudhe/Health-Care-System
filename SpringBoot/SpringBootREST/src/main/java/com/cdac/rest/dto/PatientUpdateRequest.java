package com.cdac.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientUpdateRequest(
		@NotBlank @Size(max = 100) String first_name,
		@NotBlank @Size(max = 100) String last_name,
		@NotBlank @Size(max = 255) String address,
		@NotBlank @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits") String phone_number,
		@NotBlank String gender,
		@NotBlank @Email @Size(max = 255) String email_id,
		@NotBlank @Size(max = 100) String city,
		@NotBlank @Size(max = 100) String state,
		@NotBlank @Pattern(regexp = "^\\d{6}$", message = "Pincode must be exactly 6 digits") String pincode) {
}
