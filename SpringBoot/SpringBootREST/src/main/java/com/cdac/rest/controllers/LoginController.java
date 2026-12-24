package com.cdac.rest.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.dto.AuthResponse;
import com.cdac.rest.dto.LoginRequest;
import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.security.JwtService;
import com.cdac.rest.services.LoginService;

import jakarta.validation.Valid;

@RestController
public class LoginController {

	private final LoginService loginService;
	private final JwtService jwtService;

	public LoginController(LoginService loginService, JwtService jwtService) {
		this.loginService = loginService;
		this.jwtService = jwtService;
	}

	@PostMapping("/verifyLogin")
	public ResponseEntity<AuthResponse> verifyLogin(@Valid @RequestBody LoginRequest loginRequest) {
		LoginEntity login = loginService.authenticate(loginRequest.username(), loginRequest.password());
		String token = jwtService.generateToken(login);
		int roleId = login.getRole_id() != null ? login.getRole_id().getRoleid() : 0;
		String roleName = login.getRole_id() != null ? login.getRole_id().getRolename().toUpperCase() : "USER";
		return ResponseEntity.ok(new AuthResponse(
				token,
				login.getLogin_id(),
				login.getUsername(),
				roleId,
				roleName,
				login.isApproved()));
	}

	@PatchMapping("/approve/{loginID}")
	public ResponseEntity<Void> approveLogin(@PathVariable("loginID") int loginID) {
		loginService.approveLogin(loginID);
		return ResponseEntity.ok().build();
	}

	@PatchMapping("/disapprove/{loginID}")
	public ResponseEntity<Void> disapproveLogin(@PathVariable("loginID") int loginID) {
		loginService.disapproveLogin(loginID);
		return ResponseEntity.ok().build();
	}
}
