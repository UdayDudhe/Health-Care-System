package com.cdac.rest.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.rest.entities.DoctorRegistrationEntity;

@Repository
public interface DoctorRegistrationRepository extends JpaRepository<DoctorRegistrationEntity, Integer> {

	@Query("SELECT d FROM DoctorRegistrationEntity d WHERE d.doctor_login_id.login_id = :doctorLoginId")
	Optional<DoctorRegistrationEntity> findDoctorByLoginId(@Param("doctorLoginId") int doctorLoginId);

	@Query("SELECT d FROM DoctorRegistrationEntity d WHERE d.doctor_login_id.is_approved = true")
	List<DoctorRegistrationEntity> findApprovedDoctors();

	boolean existsByEmail(String email);

	boolean existsByPhonenumber(String phonenumber);
}
