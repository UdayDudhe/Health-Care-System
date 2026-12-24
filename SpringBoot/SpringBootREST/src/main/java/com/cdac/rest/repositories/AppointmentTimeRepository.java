package com.cdac.rest.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.rest.entities.AppointmentTime;

import jakarta.persistence.LockModeType;

@Repository
public interface AppointmentTimeRepository extends JpaRepository<AppointmentTime, Integer> {

	List<AppointmentTime> findByDoctorIdAndDay(Integer doctorId, String day);

	List<AppointmentTime> findByDoctorIdAndSlotStartAndDay(Integer doctorId, String slotStart, String day);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT t FROM AppointmentTime t WHERE t.doctorId = :doctorId AND t.slotStart = :slotStart AND t.day = :day")
	List<AppointmentTime> findByDoctorSlotAndDayForUpdate(
			@Param("doctorId") Integer doctorId,
			@Param("slotStart") String slotStart,
			@Param("day") String day);

	boolean existsByDoctorIdAndSlotStartAndDay(Integer doctorId, String slotStart, String day);
}
