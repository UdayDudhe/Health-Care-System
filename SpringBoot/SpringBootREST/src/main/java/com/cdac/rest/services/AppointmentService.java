package com.cdac.rest.services;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.rest.dto.AppointmentBookingRequest;
import com.cdac.rest.entities.Appointment;
import com.cdac.rest.entities.AppointmentTime;
import com.cdac.rest.entities.DoctorRegistrationEntity;
import com.cdac.rest.entities.PatientRegistrationEntity;
import com.cdac.rest.exceptions.ConflictException;
import com.cdac.rest.exceptions.ResourceNotFoundException;
import com.cdac.rest.repositories.AppointmentRepository;
import com.cdac.rest.repositories.AppointmentTimeRepository;
import com.cdac.rest.security.AuthenticatedUser;

@Service
public class AppointmentService {

	private static final Set<String> ALLOWED_STATUSES = Set.of("Not Visited", "Visited", "Cancelled");

	private final AppointmentRepository appointmentRepository;
	private final AppointmentTimeRepository appointmentTimeRepository;
	private final DoctorRegistrationService doctorService;
	private final PatientRegistrationService patientService;

	public AppointmentService(
			AppointmentRepository appointmentRepository,
			AppointmentTimeRepository appointmentTimeRepository,
			DoctorRegistrationService doctorService,
			PatientRegistrationService patientService) {
		this.appointmentRepository = appointmentRepository;
		this.appointmentTimeRepository = appointmentTimeRepository;
		this.doctorService = doctorService;
		this.patientService = patientService;
	}

	@Transactional
	public Appointment bookAppointment(AppointmentBookingRequest request, AuthenticatedUser actor) {
		LocalDate appointmentDate = parseAppointmentDate(request.appointmentDate());
		if (appointmentDate.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("Appointment date cannot be in the past");
		}

		int targetPatientLoginId = resolvePatientLoginId(request.patientId(), actor);
		DoctorRegistrationEntity doctor = doctorService.getDoctorById(request.doctorId());
		if (doctor.getDoctor_login_id() == null || !doctor.getDoctor_login_id().isApproved()) {
			throw new ConflictException("Selected doctor is not currently available for booking");
		}
		PatientRegistrationEntity patient = patientService.getPatientByLoginId(targetPatientLoginId);

		List<AppointmentTime> slots = appointmentTimeRepository.findByDoctorSlotAndDayForUpdate(
				doctor.getDoctorid(),
				request.appointmentTime(),
				appointmentDate.toString());
		if (slots.isEmpty()) {
			throw new ResourceNotFoundException("Requested appointment slot does not exist");
		}
		AppointmentTime availableSlot = slots.stream()
				.filter(slot -> slot.getFlag() == 1)
				.findFirst()
				.orElseThrow(() -> new ConflictException("Selected slot is already booked"));

		availableSlot.setFlag(0);
		appointmentTimeRepository.save(availableSlot);

		Appointment appointment = new Appointment(
				patient,
				doctor,
				appointmentDate.toString(),
				request.appointmentTime(),
				request.notes());
		appointment.setStatus("Not Visited");
		return appointmentRepository.save(appointment);
	}

	public List<Appointment> getAppointmentsByDoctorLoginIdAndDate(Integer doctorLoginId, String appointmentDate) {
		DoctorRegistrationEntity doctor = doctorService.findDoctorByLoginId(doctorLoginId);
		return appointmentRepository.findByDoctorIdAndAppointmentDate(doctor, appointmentDate);
	}

	public List<Appointment> getAppointmentsByPatientLoginId(Integer patientLoginId) {
		PatientRegistrationEntity patient = patientService.getPatientByLoginId(patientLoginId);
		return appointmentRepository.findByPatientId(patient);
	}

	public List<Appointment> getAppointmentsByDoctorLoginId(Integer doctorLoginId) {
		DoctorRegistrationEntity doctor = doctorService.findDoctorByLoginId(doctorLoginId);
		return appointmentRepository.findByDoctorId(doctor);
	}

	public List<Appointment> getAllAppointments() {
		return appointmentRepository.findAll();
	}

	@Transactional
	public Appointment updateStatus(Integer appointmentId, String status, AuthenticatedUser actor) {
		if (!ALLOWED_STATUSES.contains(status)) {
			throw new IllegalArgumentException("Invalid status. Allowed values: " + ALLOWED_STATUSES);
		}
		Appointment appointment = getAppointmentOrThrow(appointmentId);
		verifyDoctorOwnership(appointment, actor);
		appointment.setStatus(status);
		return appointmentRepository.save(appointment);
	}

	@Transactional
	public Appointment updatePrescription(Integer appointmentId, String prescription, AuthenticatedUser actor) {
		Appointment appointment = getAppointmentOrThrow(appointmentId);
		verifyDoctorOwnership(appointment, actor);
		appointment.setPrescription(prescription);
		return appointmentRepository.save(appointment);
	}

	private Appointment getAppointmentOrThrow(Integer appointmentId) {
		return appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
	}

	private int resolvePatientLoginId(Integer requestedPatientLoginId, AuthenticatedUser actor) {
		if (actor.isAdmin() && requestedPatientLoginId != null) {
			return requestedPatientLoginId;
		}
		if (requestedPatientLoginId != null && requestedPatientLoginId != actor.loginId()) {
			throw new AccessDeniedException("Cannot book appointments on behalf of another patient");
		}
		return actor.loginId();
	}

	private void verifyDoctorOwnership(Appointment appointment, AuthenticatedUser actor) {
		if (actor.isAdmin()) {
			return;
		}
		if (appointment.getDoctorId() == null
				|| appointment.getDoctorId().getDoctor_login_id() == null
				|| appointment.getDoctorId().getDoctor_login_id().getLogin_id() != actor.loginId()) {
			throw new AccessDeniedException("You can only modify your own appointments");
		}
	}

	private LocalDate parseAppointmentDate(String rawDate) {
		try {
			return LocalDate.parse(rawDate);
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException("Appointment date must use YYYY-MM-DD format");
		}
	}
}
