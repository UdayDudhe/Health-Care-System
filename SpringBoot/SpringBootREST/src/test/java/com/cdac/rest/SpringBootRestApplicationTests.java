package com.cdac.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.cdac.rest.entities.LoginEntity;
import com.cdac.rest.entities.RoleEntity;
import com.cdac.rest.repositories.AppointmentRepository;
import com.cdac.rest.repositories.AppointmentTimeRepository;
import com.cdac.rest.repositories.DoctorRegistrationRepository;
import com.cdac.rest.repositories.LoginRepository;
import com.cdac.rest.repositories.PatientRegistrationRepository;
import com.cdac.rest.repositories.RoleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SpringBootRestApplicationTests {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	ObjectMapper objectMapper;
	@Autowired
	RoleRepository roleRepository;
	@Autowired
	LoginRepository loginRepository;
	@Autowired
	DoctorRegistrationRepository doctorRepository;
	@Autowired
	PatientRegistrationRepository patientRepository;
	@Autowired
	AppointmentRepository appointmentRepository;
	@Autowired
	AppointmentTimeRepository appointmentTimeRepository;
	@Autowired
	PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		appointmentRepository.deleteAll();
		appointmentTimeRepository.deleteAll();
		doctorRepository.deleteAll();
		patientRepository.deleteAll();
		loginRepository.deleteAll();

		RoleEntity adminRole = roleRepository.save(new RoleEntity(1, "ADMIN"));
		roleRepository.save(new RoleEntity(2, "DOCTOR"));
		roleRepository.save(new RoleEntity(3, "PATIENT"));

		loginRepository.save(new LoginEntity("adminUser", passwordEncoder.encode("Admin@123"), adminRole, true));
	}

	@Test
	void contextLoads() {
	}

	@Test
	void protectedEndpointsRequireAuthentication() throws Exception {
		mockMvc.perform(get("/getAllPatient")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/getAllDoctor")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/appointments/getall")).andExpect(status().isUnauthorized());
	}

	@Test
	void fullAuthApprovalAndBookingFlow() throws Exception {
		// Register patient -> passwords never returned in JSON, city/state/pincode serialized
		String patientJson = """
				{
				  "username": "patient1",
				  "password": "Password@1",
				  "first_name": "Asha",
				  "last_name": "Verma",
				  "address": "12 Park Street",
				  "phone_number": "9876543210",
				  "gender": "Female",
				  "email_id": "asha.verma@example.com",
				  "city": "Pune",
				  "state": "Maharashtra",
				  "pincode": "411001"
				}
				""";
		mockMvc.perform(post("/registerPatient")
				.contentType(MediaType.APPLICATION_JSON)
				.content(patientJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.city").value("Pune"))
				.andExpect(jsonPath("$.state").value("Maharashtra"))
				.andExpect(jsonPath("$.pincode").value("411001"))
				.andExpect(content().string(not(containsString("Password@1"))));

		// Register doctor -> pending approval initially
		String doctorJson = """
				{
				  "username": "doctor1",
				  "password": "Password@1",
				  "first_name": "Vikram",
				  "last_name": "Shah",
				  "address": "55 MG Road",
				  "city": "Mumbai",
				  "state": "Maharashtra",
				  "pincode": "400001",
				  "phonenumber": "9123456789",
				  "email": "vikram.shah@example.com",
				  "gender": "Male",
				  "description": "Heart specialist",
				  "specialization": "Cardiology",
				  "education": "MD Cardiology",
				  "experience": 10
				}
				""";
		MvcResult doctorResult = mockMvc.perform(post("/registerDoctor")
				.contentType(MediaType.APPLICATION_JSON)
				.content(doctorJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.specialization").value("Cardiology"))
				.andExpect(jsonPath("$.experience").value(10))
				.andExpect(jsonPath("$.doctor_login_id.is_approved").value(false))
				.andExpect(content().string(not(containsString("Password@1"))))
				.andReturn();

		JsonNode doctorNode = objectMapper.readTree(doctorResult.getResponse().getContentAsString());
		int doctorId = doctorNode.get("doctorid").asInt();
		int doctorLoginId = doctorNode.get("doctor_login_id").get("login_id").asInt();

		// Duplicate username rejected with 409
		mockMvc.perform(post("/registerDoctor")
				.contentType(MediaType.APPLICATION_JSON)
				.content(doctorJson))
				.andExpect(status().isConflict());

		// Unapproved doctor cannot log in (403)
		mockMvc.perform(post("/verifyLogin")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"doctor1\",\"password\":\"Password@1\"}"))
				.andExpect(status().isForbidden());

		// Wrong password returns 401
		mockMvc.perform(post("/verifyLogin")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"adminUser\",\"password\":\"WrongPass@1\"}"))
				.andExpect(status().isUnauthorized());

		// Admin login & approve doctor via PATCH
		String adminToken = loginAndGetToken("adminUser", "Admin@123");
		String patientToken = loginAndGetToken("patient1", "Password@1");

		// Patient cannot approve doctors or read all patients
		mockMvc.perform(patch("/approve/" + doctorLoginId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/approve/" + doctorLoginId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
				.andExpect(status().isOk());

		// Approved doctor logs in and creates slots
		String doctorToken = loginAndGetToken("doctor1", "Password@1");
		String tomorrow = LocalDate.now().plusDays(1).toString();
		mockMvc.perform(post("/setappointmentSlots")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + doctorToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "selectedSlots": ["10:00 AM", "10:00 AM"],
						  "loginId": %d,
						  "date": "%s"
						}
						""".formatted(doctorLoginId, tomorrow)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.length()").value(1));

		// Patient sees approved doctor and books slot
		mockMvc.perform(get("/getApprovedDoctors")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		String bookingPayload = """
				{
				  "doctorId": %d,
				  "appointmentDate": "%s",
				  "appointmentTime": "10:00 AM",
				  "notes": "Routine checkup"
				}
				""".formatted(doctorId, tomorrow);

		mockMvc.perform(post("/appointments/bookSlot")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content(bookingPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("Not Visited"));

		// Second booking for the same slot fails with 409 Conflict
		mockMvc.perform(post("/appointments/bookSlot")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content(bookingPayload))
				.andExpect(status().isConflict());
	}

	private String loginAndGetToken(String username, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/verifyLogin")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
				.andExpect(status().isOk())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
	}
}
