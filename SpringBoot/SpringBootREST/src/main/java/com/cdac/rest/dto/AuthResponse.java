package com.cdac.rest.dto;

public record AuthResponse(
		String token,
		int login_id,
		String username,
		int role_id,
		String role_name,
		boolean is_approved) {
}
