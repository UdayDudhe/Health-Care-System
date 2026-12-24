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
@Table(name = "doctor")
public class DoctorRegistrationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	int doctorid;

	@Column(length = 100, nullable = false)
	String first_name;

	@Column(length = 100, nullable = false)
	String last_name;

	@Column(length = 255, nullable = false)
	String address;

	@Column(length = 100, nullable = false)
	String city;

	@Column(length = 100, nullable = false)
	String state;

	@Column(length = 20, nullable = false)
	String pincode;

	@Column(length = 20, nullable = false, unique = true)
	String phonenumber;

	@Column(length = 255, nullable = false, unique = true)
	String email;

	@Column(length = 20, nullable = false)
	String gender;

	@Column(length = 1000)
	String description;

	@Column(length = 500)
	String image;

	@Column(length = 255)
	String specialization;

	@Column(length = 255)
	String education;

	@Column
	Integer experience;

	@OneToOne
	@JoinColumn(name = "doctor_login_id", unique = true)
	LoginEntity doctor_login_id;

	public DoctorRegistrationEntity() {
		super();
	}

	public DoctorRegistrationEntity(String first_name, String last_name, String address, String city,
			String state, String pincode, String phonenumber, String email, String gender, String description,
			String image, String specialization, String education, Integer experience, LoginEntity doctor_login_id) {
		super();
		this.first_name = first_name;
		this.last_name = last_name;
		this.address = address;
		this.city = city;
		this.state = state;
		this.pincode = pincode;
		this.phonenumber = phonenumber;
		this.email = email;
		this.gender = gender;
		this.description = description;
		this.image = image;
		this.specialization = specialization;
		this.education = education;
		this.experience = experience;
		this.doctor_login_id = doctor_login_id;
	}

	public int getDoctorid() {
		return doctorid;
	}

	public void setDoctorid(int doctorid) {
		this.doctorid = doctorid;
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

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public String getPhonenumber() {
		return phonenumber;
	}

	public void setPhonenumber(String phonenumber) {
		this.phonenumber = phonenumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getSpecialization() {
		return specialization;
	}

	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}

	public String getEducation() {
		return education;
	}

	public void setEducation(String education) {
		this.education = education;
	}

	public Integer getExperience() {
		return experience;
	}

	public void setExperience(Integer experience) {
		this.experience = experience;
	}

	public LoginEntity getDoctor_login_id() {
		return doctor_login_id;
	}

	public void setDoctor_login_id(LoginEntity doctor_login_id) {
		this.doctor_login_id = doctor_login_id;
	}

	@Override
	public String toString() {
		return "DoctorRegistrationEntity [doctorid=" + doctorid + ", first_name=" + first_name + ", last_name="
				+ last_name + ", specialization=" + specialization + ", education=" + education + ", experience="
				+ experience + "]";
	}
}
