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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.dto.DoctorRegistrationRequest;
import com.cdac.rest.dto.DoctorResponse;
import com.cdac.rest.entities.DoctorRegistrationEntity;
import com.cdac.rest.security.AuthenticatedUser;
import com.cdac.rest.services.DoctorRegistrationService;

import jakarta.validation.Valid;

@RestController
public class DoctorRegistrationController {

	private final DoctorRegistrationService doctorService;

	public DoctorRegistrationController(DoctorRegistrationService doctorService) {
		this.doctorService = doctorService;
	}

	@GetMapping("/getAllDoctor")
	public List<DoctorResponse> getAllDoctor() {
		return doctorService.getAllDoctor().stream().map(DoctorResponse::from).toList();
	}

	@GetMapping("/getApprovedDoctors")
	public List<DoctorResponse> getApprovedDoctors() {
		return doctorService.getApprovedDoctors().stream().map(DoctorResponse::from).toList();
	}

	@PostMapping("/registerDoctor")
	public ResponseEntity<DoctorResponse> registerDoctor(@Valid @RequestBody DoctorRegistrationRequest request) {
		DoctorRegistrationEntity saved = doctorService.registerDoctor(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(DoctorResponse.from(saved));
	}

	@DeleteMapping("/deleteDoctor/{doctor_id}")
	public ResponseEntity<Void> deleteDoctor(@PathVariable("doctor_id") int doctorId) {
		doctorService.deleteDoctorById(doctorId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/getdoctorprofile/{doctorLoginId}")
	public ResponseEntity<DoctorResponse> getDoctorByLoginId(
			@PathVariable int doctorLoginId,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		if (!actor.isAdmin() && actor.loginId() != doctorLoginId) {
			throw new AccessDeniedException("You can only view your own doctor profile");
		}
		DoctorRegistrationEntity doctor = doctorService.findDoctorByLoginId(doctorLoginId);
		return ResponseEntity.ok(DoctorResponse.from(doctor));
	}
}
