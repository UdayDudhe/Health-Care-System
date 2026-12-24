package com.cdac.rest.dto;

import com.cdac.rest.entities.DoctorRegistrationEntity;
import com.cdac.rest.entities.LoginEntity;

public record DoctorResponse(
		int doctorid,
		String first_name,
		String last_name,
		String address,
		String city,
		String state,
		String pincode,
		String phonenumber,
		String email,
		String gender,
		String description,
		String image,
		String specialization,
		String education,
		Integer experience,
		LoginSummary doctor_login_id) {

	public record LoginSummary(int login_id, String username, boolean is_approved) {
	}

	public static DoctorResponse from(DoctorRegistrationEntity entity) {
		LoginEntity login = entity.getDoctor_login_id();
		LoginSummary summary = login == null ? null
				: new LoginSummary(login.getLogin_id(), login.getUsername(), login.isApproved());
		return new DoctorResponse(
				entity.getDoctorid(),
				entity.getFirst_name(),
				entity.getLast_name(),
				entity.getAddress(),
				entity.getCity(),
				entity.getState(),
				entity.getPincode(),
				entity.getPhonenumber(),
				entity.getEmail(),
				entity.getGender(),
				entity.getDescription(),
				entity.getImage(),
				entity.getSpecialization(),
				entity.getEducation(),
				entity.getExperience(),
				summary);
	}
}
