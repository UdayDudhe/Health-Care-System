package com.cdac.rest.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.rest.entities.Specialization;
import com.cdac.rest.services.SpecializationService;

@RestController
public class SpecializationController {

	private final SpecializationService specializationService;

	public SpecializationController(SpecializationService specializationService) {
		this.specializationService = specializationService;
	}

	@GetMapping("/getall")
	public List<Specialization> getAll() {
		return specializationService.getAll();
	}
}
