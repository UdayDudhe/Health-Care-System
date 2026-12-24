package com.cdac.rest.dto;

import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.entities.PatientRegistrationEntity;

public record PatientResponse(
		int patient_id,
		String first_name,
		String last_name,
		String address,
		String phone_number,
		String gender,
		String email_id,
		String city,
		String state,
		String pincode,
		LoginSummary patient_login_id) {

	public record LoginSummary(int login_id, String username, boolean is_approved) {
	}

	public static PatientResponse from(PatientRegistrationEntity entity) {
		LoginEntity login = entity.getPatient_login_id();
		LoginSummary summary = login == null ? null
				: new LoginSummary(login.getLogin_id(), login.getUsername(), login.isApproved());
		return new PatientResponse(
				entity.getPatient_id(),
				entity.getFirst_name(),
				entity.getLast_name(),
				entity.getAddress(),
				String.valueOf(entity.getPhone_number()),
				entity.getGender(),
				entity.getEmail_id(),
				entity.getCity(),
				entity.getState(),
				String.valueOf(entity.getPincode()),
				summary);
	}
}
