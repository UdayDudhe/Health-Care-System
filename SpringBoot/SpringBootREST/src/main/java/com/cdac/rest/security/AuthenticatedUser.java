package com.cdac.rest.security;

public record AuthenticatedUser(int loginId, String username, int roleId, String roleName) {
	public boolean isAdmin() {
		return "ADMIN".equalsIgnoreCase(roleName);
	}
}
