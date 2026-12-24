package com.cdac.rest.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.dto.PatientRegistrationRequest;
import com.cdac.rest.dto.PatientResponse;
import com.cdac.rest.dto.PatientUpdateRequest;
import com.cdac.rest.entities.PatientRegistrationEntity;
import com.cdac.rest.security.AuthenticatedUser;
import com.cdac.rest.services.PatientRegistrationService;

import jakarta.validation.Valid;

@RestController
public class PatientRegistrationController {

	private final PatientRegistrationService patientService;

	public PatientRegistrationController(PatientRegistrationService patientService) {
		this.patientService = patientService;
	}

	@GetMapping("/getAllPatient")
	public List<PatientResponse> getAll() {
		return patientService.getAllPatient().stream().map(PatientResponse::from).toList();
	}

	@PostMapping("/registerPatient")
	public ResponseEntity<PatientResponse> registerPatient(@Valid @RequestBody PatientRegistrationRequest request) {
		PatientRegistrationEntity saved = patientService.registerPatient(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(PatientResponse.from(saved));
	}

	@DeleteMapping("/deletePatient/{patient_id}")
	public ResponseEntity<Void> deletePatient(@PathVariable("patient_id") int patientId) {
		patientService.deletePatientById(patientId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/getpatientprofile/{patientLoginId}")
	public ResponseEntity<PatientResponse> getPatientByLoginId(
			@PathVariable int patientLoginId,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		verifyOwnership(patientLoginId, actor);
		PatientRegistrationEntity patient = patientService.getPatientByLoginId(patientLoginId);
		return ResponseEntity.ok(PatientResponse.from(patient));
	}

	@PutMapping("/patientupdate/{patientLoginId}")
	public ResponseEntity<PatientResponse> updatePatient(
			@PathVariable("patientLoginId") int patientLoginId,
			@Valid @RequestBody PatientUpdateRequest request,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		verifyOwnership(patientLoginId, actor);
		PatientRegistrationEntity updated = patientService.updatePatient(patientLoginId, request);
		return ResponseEntity.ok(PatientResponse.from(updated));
	}

	private void verifyOwnership(int patientLoginId, AuthenticatedUser actor) {
		if (!actor.isAdmin() && actor.loginId() != patientLoginId) {
			throw new AccessDeniedException("You can only access your own patient profile");
		}
	}
}
