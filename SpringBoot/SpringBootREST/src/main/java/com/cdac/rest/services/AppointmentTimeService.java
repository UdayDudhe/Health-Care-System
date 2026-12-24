package com.cdac.rest.services;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.rest.entities.AppointmentTime;
import com.cdac.rest.entities.DoctorRegistrationEntity;
import com.cdac.rest.repositories.AppointmentTimeRepository;

@Service
public class AppointmentTimeService {

	private final AppointmentTimeRepository appointmentTimeRepository;
	private final DoctorRegistrationService doctorService;

	public AppointmentTimeService(
			AppointmentTimeRepository appointmentTimeRepository,
			DoctorRegistrationService doctorService) {
		this.appointmentTimeRepository = appointmentTimeRepository;
		this.doctorService = doctorService;
	}

	@Transactional
	public List<AppointmentTime> createSlots(int doctorLoginId, String date, List<String> selectedSlots) {
		LocalDate parsedDate = parseFutureOrTodayDate(date);
		DoctorRegistrationEntity doctor = doctorService.findDoctorByLoginId(doctorLoginId);
		Integer doctorId = doctor.getDoctorid();

		Set<String> uniqueSlots = new LinkedHashSet<>();
		for (String slot : selectedSlots) {
			if (slot != null && !slot.isBlank()) {
				uniqueSlots.add(slot.trim());
			}
		}
		if (uniqueSlots.isEmpty()) {
			throw new IllegalArgumentException("At least one valid time slot is required");
		}

		List<AppointmentTime> saved = new ArrayList<>();
		for (String slot : uniqueSlots) {
			if (!appointmentTimeRepository.existsByDoctorIdAndSlotStartAndDay(doctorId, slot, parsedDate.toString())) {
				AppointmentTime appointmentTime = new AppointmentTime();
				appointmentTime.setDoctorId(doctorId);
				appointmentTime.setSlotStart(slot);
				appointmentTime.setFlag(1);
				appointmentTime.setDay(parsedDate.toString());
				saved.add(appointmentTimeRepository.save(appointmentTime));
			}
		}
		return saved;
	}

	public List<AppointmentTime> getAppointmentTimesByDoctorAndDate(Integer doctorId, String date) {
		return appointmentTimeRepository.findByDoctorIdAndDay(doctorId, date);
	}

	public List<AppointmentTime> getAppointmentTimesByDoctorSlotAndDate(Integer doctorId, String slotStart, String date) {
		return appointmentTimeRepository.findByDoctorIdAndSlotStartAndDay(doctorId, slotStart, date);
	}

	private LocalDate parseFutureOrTodayDate(String rawDate) {
		try {
			LocalDate date = LocalDate.parse(rawDate);
			if (date.isBefore(LocalDate.now())) {
				throw new IllegalArgumentException("Date cannot be in the past");
			}
			return date;
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException("Date must use YYYY-MM-DD format");
		}
	}
}
