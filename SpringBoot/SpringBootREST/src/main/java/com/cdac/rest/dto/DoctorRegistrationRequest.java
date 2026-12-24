package com.cdac.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DoctorRegistrationRequest(
		@NotBlank(message = "Username is required")
		@Pattern(regexp = "^[a-zA-Z0-9]{3,45}$", message = "Username must be 3-45 alphanumeric characters")
		String username,

		@NotBlank(message = "Password is required")
		@Pattern(
				regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
				message = "Password must be at least 8 characters with uppercase, lowercase, digit, and special character")
		String password,

		@NotBlank(message = "First name is required")
		@Size(max = 100)
		String first_name,

		@NotBlank(message = "Last name is required")
		@Size(max = 100)
		String last_name,

		@NotBlank(message = "Address is required")
		@Size(max = 255)
		String address,

		@NotBlank(message = "City is required")
		@Size(max = 100)
		String city,

		@NotBlank(message = "State is required")
		@Size(max = 100)
		String state,

		@NotBlank(message = "Pincode is required")
		@Pattern(regexp = "^\\d{6}$", message = "Pincode must be exactly 6 digits")
		String pincode,

		@NotBlank(message = "Phone number is required")
		@Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
		String phonenumber,

		@NotBlank(message = "Email is required")
		@Email(message = "Invalid email format")
		@Size(max = 255)
		String email,

		@NotBlank(message = "Gender is required")
		String gender,

		@NotBlank(message = "Description is required")
		@Size(max = 1000)
		String description,

		String image,

		@NotBlank(message = "Specialization is required")
		@Size(max = 255)
		String specialization,

		@NotBlank(message = "Education is required")
		@Size(max = 255)
		String education,

		@Min(value = 0, message = "Experience cannot be negative")
		@Max(value = 70, message = "Experience cannot exceed 70 years")
		Integer experience) {
}
