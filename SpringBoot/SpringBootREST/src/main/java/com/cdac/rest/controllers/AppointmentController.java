package com.cdac.rest.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.dto.AppointmentBookingRequest;
import com.cdac.rest.dto.AppointmentResponse;
import com.cdac.rest.dto.AppointmentStatusRequest;
import com.cdac.rest.dto.PrescriptionRequest;
import com.cdac.rest.entities.Appointment;
import com.cdac.rest.security.AuthenticatedUser;
import com.cdac.rest.services.AppointmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;

	public AppointmentController(AppointmentService appointmentService) {
		this.appointmentService = appointmentService;
	}

	@PostMapping("/bookSlot")
	public ResponseEntity<AppointmentResponse> createAppointment(
			@Valid @RequestBody AppointmentBookingRequest request,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		Appointment saved = appointmentService.bookAppointment(request, actor);
		return ResponseEntity.status(HttpStatus.CREATED).body(AppointmentResponse.from(saved));
	}

	@GetMapping("/getAppointments/{doctorLoginId}/{appointmentDate}")
	public ResponseEntity<List<AppointmentResponse>> getAppointmentsByDateAndDoctorId(
			@PathVariable("doctorLoginId") Integer doctorLoginId,
			@PathVariable("appointmentDate") String appointmentDate,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		verifyOwnership(doctorLoginId, actor, "doctor");
		List<AppointmentResponse> appointments = appointmentService
				.getAppointmentsByDoctorLoginIdAndDate(doctorLoginId, appointmentDate)
				.stream()
				.map(AppointmentResponse::from)
				.toList();
		return ResponseEntity.ok(appointments);
	}

	@GetMapping("/getAscAppointments/{doctorLoginId}/{appointmentDate}")
	public ResponseEntity<List<AppointmentResponse>> getAscAppointmentsByDateAndDoctorId(
			@PathVariable("doctorLoginId") Integer doctorLoginId,
			@PathVariable("appointmentDate") String appointmentDate,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		return getAppointmentsByDateAndDoctorId(doctorLoginId, appointmentDate, actor);
	}

	@GetMapping("/getAppointments/{patientLoginId}")
	public ResponseEntity<List<AppointmentResponse>> getAppointmentsByPatientLoginId(
			@PathVariable("patientLoginId") Integer patientLoginId,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		verifyOwnership(patientLoginId, actor, "patient");
		List<AppointmentResponse> appointments = appointmentService
				.getAppointmentsByPatientLoginId(patientLoginId)
				.stream()
				.map(AppointmentResponse::from)
				.toList();
		return ResponseEntity.ok(appointments);
	}

	@PutMapping("/updateStatus/{appointmentId}")
	public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
			@PathVariable("appointmentId") Integer appointmentId,
			@Valid @RequestBody AppointmentStatusRequest request,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		Appointment updated = appointmentService.updateStatus(appointmentId, request.status(), actor);
		return ResponseEntity.ok(AppointmentResponse.from(updated));
	}

	@PutMapping("/{id}/prescription")
	public ResponseEntity<AppointmentResponse> updatePrescription(
			@PathVariable("id") Integer id,
			@Valid @RequestBody PrescriptionRequest request,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		Appointment updated = appointmentService.updatePrescription(id, request.prescription(), actor);
		return ResponseEntity.ok(AppointmentResponse.from(updated));
	}

	@GetMapping("/getall")
	public List<AppointmentResponse> getAllAppointments() {
		return appointmentService.getAllAppointments().stream().map(AppointmentResponse::from).toList();
	}

	@GetMapping("/getDoctorAppointments/{doctorLoginId}")
	public ResponseEntity<List<AppointmentResponse>> getAppointmentsByDoctorLoginId(
			@PathVariable("doctorLoginId") Integer doctorLoginId,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		verifyOwnership(doctorLoginId, actor, "doctor");
		List<AppointmentResponse> appointments = appointmentService
				.getAppointmentsByDoctorLoginId(doctorLoginId)
				.stream()
				.map(AppointmentResponse::from)
				.toList();
		return ResponseEntity.ok(appointments);
	}

	private void verifyOwnership(Integer targetLoginId, AuthenticatedUser actor, String roleLabel) {
		if (!actor.isAdmin() && !targetLoginId.equals(actor.loginId())) {
			throw new AccessDeniedException("You can only view your own " + roleLabel + " appointments");
		}
	}
}
