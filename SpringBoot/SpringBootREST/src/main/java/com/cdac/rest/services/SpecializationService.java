package com.cdac.rest.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cdac.rest.entities.Specialization;
import com.cdac.rest.repositories.SpecializationRepository;

@Service
public class SpecializationService {

	private final SpecializationRepository sprepo;

	public SpecializationService(SpecializationRepository sprepo) {
		this.sprepo = sprepo;
	}

	public List<Specialization> getAll() {
		return sprepo.findAll();
	}
}
