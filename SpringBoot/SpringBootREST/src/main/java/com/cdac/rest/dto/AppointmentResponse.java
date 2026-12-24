package com.cdac.rest.dto;

import com.cdac.rest.entities.Appointment;

public record AppointmentResponse(
		Integer id,
		PatientResponse patientId,
		DoctorResponse doctorId,
		String appointmentDate,
		String appointmentTime,
		String notes,
		String status,
		String prescription) {

	public static AppointmentResponse from(Appointment appointment) {
		return new AppointmentResponse(
				appointment.getId(),
				appointment.getPatientId() == null ? null : PatientResponse.from(appointment.getPatientId()),
				appointment.getDoctorId() == null ? null : DoctorResponse.from(appointment.getDoctorId()),
				appointment.getAppointmentDate(),
				appointment.getAppointmentTime(),
				appointment.getNotes(),
				appointment.getStatus(),
				appointment.getPrescription());
	}
}
