package com.cdac.rest.services;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.rest.dto.DoctorRegistrationRequest;
import com.cdac.rest.entities.DoctorRegistrationEntity;
import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.entities.RoleEntity;
import com.cdac.rest.exceptions.ConflictException;
import com.cdac.rest.exceptions.ResourceNotFoundException;
import com.cdac.rest.repositories.DoctorRegistrationRepository;

@Service
public class DoctorRegistrationService {

	private static final int DOCTOR_ROLE_ID = 2;

	private final DoctorRegistrationRepository doctorRepo;
	private final LoginService loginService;
	private final RoleService roleService;
	private final PasswordEncoder passwordEncoder;

	public DoctorRegistrationService(
			DoctorRegistrationRepository doctorRepo,
			LoginService loginService,
			RoleService roleService,
			PasswordEncoder passwordEncoder) {
		this.doctorRepo = doctorRepo;
		this.loginService = loginService;
		this.roleService = roleService;
		this.passwordEncoder = passwordEncoder;
	}

	public List<DoctorRegistrationEntity> getAllDoctor() {
		return doctorRepo.findAll();
	}

	public List<DoctorRegistrationEntity> getApprovedDoctors() {
		return doctorRepo.findApprovedDoctors();
	}

	@Transactional
	public DoctorRegistrationEntity registerDoctor(DoctorRegistrationRequest request) {
		if (loginService.usernameExists(request.username())) {
			throw new ConflictException("Username is already taken");
		}
		if (doctorRepo.existsByEmail(request.email())) {
			throw new ConflictException("Email is already registered");
		}
		if (doctorRepo.existsByPhonenumber(request.phonenumber())) {
			throw new ConflictException("Phone number is already registered");
		}

		RoleEntity doctorRole = roleService.getRole(DOCTOR_ROLE_ID);
		String hashedPassword = passwordEncoder.encode(request.password());
		LoginEntity login = loginService.save(new LoginEntity(request.username(), hashedPassword, doctorRole, false));

		DoctorRegistrationEntity doctor = new DoctorRegistrationEntity(
				request.first_name(),
				request.last_name(),
				request.address(),
				request.city(),
				request.state(),
				request.pincode(),
				request.phonenumber(),
				request.email(),
				request.gender(),
				request.description(),
				request.image(),
				request.specialization(),
				request.education(),
				request.experience(),
				login);
		return doctorRepo.save(doctor);
	}

	public DoctorRegistrationEntity findDoctorByLoginId(int doctorLoginId) {
		return doctorRepo.findDoctorByLoginId(doctorLoginId)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found for login ID: " + doctorLoginId));
	}

	public DoctorRegistrationEntity getDoctorById(int doctorId) {
		return doctorRepo.findById(doctorId)
				.orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
	}

	@Transactional
	public void deleteDoctorById(int doctorId) {
		if (!doctorRepo.existsById(doctorId)) {
			throw new ResourceNotFoundException("Doctor not found: " + doctorId);
		}
		doctorRepo.deleteById(doctorId);
	}
}
