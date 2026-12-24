package com.cdac.rest.security;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.cdac.rest.exceptions.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final ObjectMapper objectMapper;
	private final List<String> allowedOrigins;

	public SecurityConfig(
			JwtAuthenticationFilter jwtAuthenticationFilter,
			ObjectMapper objectMapper,
			@Value("${app.cors.allowed-origins:http://localhost:3000}") String allowedOriginsCsv) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.objectMapper = objectMapper;
		this.allowedOrigins = Arrays.stream(allowedOriginsCsv.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.cors(cors -> cors.configurationSource(corsConfigurationSource()))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(exceptions -> exceptions
						.authenticationEntryPoint((req, res, ex) ->
								writeError(res, HttpStatus.UNAUTHORIZED, "Authentication required"))
						.accessDeniedHandler((req, res, ex) ->
								writeError(res, HttpStatus.FORBIDDEN, "You do not have permission to perform this action")))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/verifyLogin", "/registerDoctor", "/registerPatient").permitAll()
						.requestMatchers(HttpMethod.GET, "/getall").permitAll()

						// Admin-only endpoints
						.requestMatchers(HttpMethod.GET, "/getAllDoctor", "/getAllPatient", "/appointments/getall").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/approve/*", "/disapprove/*").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/deleteDoctor/*", "/deletePatient/*").hasRole("ADMIN")

						// Patient / Admin endpoints
						.requestMatchers(HttpMethod.GET, "/getApprovedDoctors", "/getAllDoctor/*/*", "/getByDoctorSlotAndDay/*/*/*")
								.hasAnyRole("PATIENT", "ADMIN", "DOCTOR")
						.requestMatchers(HttpMethod.POST, "/appointments/bookSlot").hasAnyRole("PATIENT", "ADMIN")
						.requestMatchers(HttpMethod.GET, "/appointments/getAppointments/*", "/getpatientprofile/*")
								.hasAnyRole("PATIENT", "ADMIN")
						.requestMatchers(HttpMethod.PUT, "/patientupdate/*").hasAnyRole("PATIENT", "ADMIN")

						// Doctor / Admin endpoints
						.requestMatchers(HttpMethod.POST, "/setappointmentSlots").hasAnyRole("DOCTOR", "ADMIN")
						.requestMatchers(HttpMethod.GET,
								"/appointments/getDoctorAppointments/*",
								"/appointments/getAscAppointments/*/*",
								"/appointments/getAppointments/*/*",
								"/getdoctorprofile/*").hasAnyRole("DOCTOR", "ADMIN")
						.requestMatchers(HttpMethod.PUT,
								"/appointments/updateStatus/*",
								"/appointments/*/prescription").hasAnyRole("DOCTOR", "ADMIN")

						.anyRequest().authenticated())
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(allowedOrigins);
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		config.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}

	private void writeError(HttpServletResponse response, HttpStatus status, String message) throws java.io.IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		ApiError error = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, Map.of());
		objectMapper.writeValue(response.getOutputStream(), error);
	}
}
