package com.cdac.rest.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.dto.AppointmentSlotsRequest;
import com.cdac.rest.entities.AppointmentTime;
import com.cdac.rest.security.AuthenticatedUser;
import com.cdac.rest.services.AppointmentTimeService;

import jakarta.validation.Valid;

@RestController
public class AppointmentTimeController {

	private final AppointmentTimeService appointmentTimeService;

	public AppointmentTimeController(AppointmentTimeService appointmentTimeService) {
		this.appointmentTimeService = appointmentTimeService;
	}

	@PostMapping("/setappointmentSlots")
	public ResponseEntity<List<AppointmentTime>> addAppointmentTimes(
			@Valid @RequestBody AppointmentSlotsRequest request,
			@AuthenticationPrincipal AuthenticatedUser actor) {
		int targetDoctorLoginId = actor.isAdmin() && request.loginId() != null
				? request.loginId()
				: actor.loginId();
		if (!actor.isAdmin() && request.loginId() != null && !request.loginId().equals(actor.loginId())) {
			throw new AccessDeniedException("You can only set appointment slots for yourself");
		}
		List<AppointmentTime> saved = appointmentTimeService.createSlots(
				targetDoctorLoginId,
				request.date(),
				request.selectedSlots());
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@GetMapping("/getAllDoctor/{date}/{doctorId}")
	public List<AppointmentTime> getSlotsByDateAndDoctor(
			@PathVariable String date,
			@PathVariable Integer doctorId) {
		return appointmentTimeService.getAppointmentTimesByDoctorAndDate(doctorId, date);
	}

	@GetMapping("/getByDoctorSlotAndDay/{doctorId}/{slotStart}/{date}")
	public List<AppointmentTime> getByDoctorSlotAndDay(
			@PathVariable Integer doctorId,
			@PathVariable String slotStart,
			@PathVariable String date) {
		return appointmentTimeService.getAppointmentTimesByDoctorSlotAndDate(doctorId, slotStart, date);
	}
}
