package com.cdac.rest.services;

import org.springframework.stereotype.Service;

import com.cdac.rest.entities.RoleEntity;
import com.cdac.rest.exceptions.ResourceNotFoundException;
import com.cdac.rest.repositories.RoleRepository;

@Service
public class RoleService {

	private final RoleRepository roleRepo;

	public RoleService(RoleRepository roleRepo) {
		this.roleRepo = roleRepo;
	}

	public RoleEntity getRole(int id) {
		return roleRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Role not found: " + id));
	}
}
