package com.cdac.rest.services;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.rest.dto.PatientRegistrationRequest;
import com.cdac.rest.dto.PatientUpdateRequest;
import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.entities.PatientRegistrationEntity;
import com.cdac.rest.entities.RoleEntity;
import com.cdac.rest.exceptions.ConflictException;
import com.cdac.rest.exceptions.ResourceNotFoundException;
import com.cdac.rest.repositories.PatientRegistrationRepository;

@Service
public class PatientRegistrationService {

	private static final int PATIENT_ROLE_ID = 3;

	private final PatientRegistrationRepository patientRepo;
	private final LoginService loginService;
	private final RoleService roleService;
	private final PasswordEncoder passwordEncoder;

	public PatientRegistrationService(
			PatientRegistrationRepository patientRepo,
			LoginService loginService,
			RoleService roleService,
			PasswordEncoder passwordEncoder) {
		this.patientRepo = patientRepo;
		this.loginService = loginService;
		this.roleService = roleService;
		this.passwordEncoder = passwordEncoder;
	}

	public List<PatientRegistrationEntity> getAllPatient() {
		return patientRepo.findAll();
	}

	@Transactional
	public PatientRegistrationEntity registerPatient(PatientRegistrationRequest request) {
		if (loginService.usernameExists(request.username())) {
			throw new ConflictException("Username is already taken");
		}
		long phone = parseLongField(request.phone_number(), "phone_number");
		long pincode = parseLongField(request.pincode(), "pincode");
		if (patientRepo.existsByEmail(request.email_id())) {
			throw new ConflictException("Email is already registered");
		}
		if (patientRepo.existsByPhoneNumber(phone)) {
			throw new ConflictException("Phone number is already registered");
		}

		RoleEntity patientRole = roleService.getRole(PATIENT_ROLE_ID);
		String hashedPassword = passwordEncoder.encode(request.password());
		LoginEntity login = loginService.save(new LoginEntity(request.username(), hashedPassword, patientRole, true));

		PatientRegistrationEntity patient = new PatientRegistrationEntity(
				request.first_name(),
				request.last_name(),
				request.address(),
				phone,
				request.gender(),
				request.email_id(),
				request.city(),
				request.state(),
				pincode,
				login);
		return patientRepo.save(patient);
	}

	public PatientRegistrationEntity getPatientByLoginId(int patientLoginId) {
		return patientRepo.findPatientByLoginId(patientLoginId)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found for login ID: " + patientLoginId));
	}

	@Transactional
	public PatientRegistrationEntity updatePatient(int patientLoginId, PatientUpdateRequest request) {
		PatientRegistrationEntity patient = getPatientByLoginId(patientLoginId);
		patient.setFirst_name(request.first_name());
		patient.setLast_name(request.last_name());
		patient.setAddress(request.address());
		patient.setPhone_number(parseLongField(request.phone_number(), "phone_number"));
		patient.setGender(request.gender());
		patient.setEmail_id(request.email_id());
		patient.setCity(request.city());
		patient.setState(request.state());
		patient.setPincode(parseLongField(request.pincode(), "pincode"));
		return patientRepo.save(patient);
	}

	@Transactional
	public void deletePatientById(int patientId) {
		if (!patientRepo.existsById(patientId)) {
			throw new ResourceNotFoundException("Patient not found: " + patientId);
		}
		patientRepo.deleteById(patientId);
	}

	private long parseLongField(String raw, String fieldName) {
		try {
			return Long.parseLong(raw);
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException("Invalid numeric value for " + fieldName);
		}
	}
}
