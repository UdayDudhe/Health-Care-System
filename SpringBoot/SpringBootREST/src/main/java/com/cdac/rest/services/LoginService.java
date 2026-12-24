package com.cdac.rest.services;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.exceptions.ResourceNotFoundException;
import com.cdac.rest.repositories.LoginRepository;

@Service
public class LoginService {

	private final LoginRepository loginRepo;
	private final PasswordEncoder passwordEncoder;

	public LoginService(LoginRepository loginRepo, PasswordEncoder passwordEncoder) {
		this.loginRepo = loginRepo;
		this.passwordEncoder = passwordEncoder;
	}

	public LoginEntity authenticate(String username, String rawPassword) {
		LoginEntity login = loginRepo.findByUsername(username)
				.orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

		if (!passwordEncoder.matches(rawPassword, login.getPassword())) {
			throw new BadCredentialsException("Invalid username or password");
		}
		if (!login.isApproved()) {
			throw new DisabledException("Account is pending admin approval");
		}
		return login;
	}

	public boolean usernameExists(String username) {
		return loginRepo.existsByUsername(username);
	}

	public LoginEntity save(LoginEntity le) {
		return loginRepo.save(le);
	}

	@Transactional
	public void approveLogin(int loginID) {
		LoginEntity loginObject = loginRepo.findById(loginID)
				.orElseThrow(() -> new ResourceNotFoundException("Login not found: " + loginID));
		loginObject.setApproved(true);
		loginRepo.save(loginObject);
	}

	@Transactional
	public void disapproveLogin(int loginID) {
		LoginEntity loginObject = loginRepo.findById(loginID)
				.orElseThrow(() -> new ResourceNotFoundException("Login not found: " + loginID));
		loginObject.setApproved(false);
		loginRepo.save(loginObject);
	}
}
