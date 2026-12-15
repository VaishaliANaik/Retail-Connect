package com.retailconnect.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.entity.LoginDetails;
import com.retailconnect.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service 
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService{	
	public final UserRepository userRepository;
	
	@Override
	public List<AdminUserDTO> getAllUsers() {
		
		return userRepository.findAll()
	            .stream()
	            .map(user -> new AdminUserDTO(
	                    user.getId(),
	                    user.getFullName(),
	                    user.getEmail(),
	                    user.getPhone(),
	                    user.getRole(),
	                    user.isActive()
	            ))
	            .toList();
	}
	
}
