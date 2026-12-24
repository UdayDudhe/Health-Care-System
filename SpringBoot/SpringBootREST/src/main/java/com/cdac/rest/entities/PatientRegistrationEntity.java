package com.cdac.rest.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "patient")
public class PatientRegistrationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	int patient_id;

	@Column(length = 100, nullable = false)
	String first_name;

	@Column(length = 100, nullable = false)
	String last_name;

	@Column(length = 255, nullable = false)
	String address;

	@Column(nullable = false, unique = true)
	long phone_number;

	@Column(length = 20, nullable = false)
	String gender;

	@Column(length = 255, nullable = false, unique = true)
	String email_id;

	@Column(length = 100, nullable = false)
	String city;

	@Column(length = 100, nullable = false)
	String state;

	@Column(nullable = false)
	long pincode;

	@OneToOne
	@JoinColumn(name = "patient_login_id", unique = true)
	LoginEntity patient_login_id;

	public PatientRegistrationEntity() {
		super();
	}

	public PatientRegistrationEntity(String first_name, String last_name, String address, long phone_number,
			String gender, String email_id, String city, String state, long pincode, LoginEntity patient_login_id) {
		super();
		this.first_name = first_name;
		this.last_name = last_name;
		this.address = address;
		this.phone_number = phone_number;
		this.gender = gender;
		this.email_id = email_id;
		this.city = city;
		this.state = state;
		this.pincode = pincode;
		this.patient_login_id = patient_login_id;
	}

	public int getPatient_id() {
		return patient_id;
	}

	public void setPatient_id(int patient_id) {
		this.patient_id = patient_id;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public long getPhone_number() {
		return phone_number;
	}

	public void setPhone_number(long phone_number) {
		this.phone_number = phone_number;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getEmail_id() {
		return email_id;
	}

	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public long getPincode() {
		return pincode;
	}

	public void setPincode(long pincode) {
		this.pincode = pincode;
	}

	public LoginEntity getPatient_login_id() {
		return patient_login_id;
	}

	public void setPatient_login_id(LoginEntity patient_login_id) {
		this.patient_login_id = patient_login_id;
	}
}
