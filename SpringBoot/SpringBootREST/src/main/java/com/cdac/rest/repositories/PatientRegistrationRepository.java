package com.cdac.rest.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.rest.entities.PatientRegistrationEntity;

@Repository
public interface PatientRegistrationRepository extends JpaRepository<PatientRegistrationEntity, Integer> {

	@Query("SELECT p FROM PatientRegistrationEntity p WHERE p.patient_login_id.login_id = :patientLoginId")
	Optional<PatientRegistrationEntity> findPatientByLoginId(@Param("patientLoginId") int patientLoginId);

	@Query("SELECT COUNT(p) > 0 FROM PatientRegistrationEntity p WHERE p.email_id = :email")
	boolean existsByEmail(@Param("email") String email);

	@Query("SELECT COUNT(p) > 0 FROM PatientRegistrationEntity p WHERE p.phone_number = :phone")
	boolean existsByPhoneNumber(@Param("phone") long phone);

	@Modifying
	@Query("UPDATE PatientRegistrationEntity p SET p.first_name = :firstname, p.last_name = :lastname, "
			+ "p.address = :paddress, p.phone_number = :pphoneno, p.gender = :pgender, p.email_id = :pemail, "
			+ "p.city = :pcity, p.state = :pstate, p.pincode = :ppincode "
			+ "WHERE p.patient_login_id.login_id = :patientLoginId")
	int updatePatient(
			@Param("firstname") String firstname,
			@Param("lastname") String lastname,
			@Param("paddress") String paddress,
			@Param("pphoneno") long pphoneno,
			@Param("pgender") String pgender,
			@Param("pemail") String pemail,
			@Param("pcity") String pcity,
			@Param("pstate") String pstate,
			@Param("ppincode") long ppincode,
			@Param("patientLoginId") int patientLoginId);
}
