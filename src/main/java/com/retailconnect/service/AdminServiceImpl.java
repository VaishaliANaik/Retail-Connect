
package com.retailconnect.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.entity.LoginDetails;
import com.retailconnect.entity.LoginDetailsShopkeer;
import com.retailconnect.enums.Role;
import com.retailconnect.enums.VerificationStatus;
import com.retailconnect.exception.DuplicateResourceException;
import com.retailconnect.exception.ResourceNotFoundException;
import com.retailconnect.repository.ShopKeeperRepository;
import com.retailconnect.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ShopKeeperRepository shopKeeperRepository;

    // Retrieve all registered users
    @Override
    public List<AdminUserDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user ->                             
                new AdminUserDTO(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole(),
                        user.isActive()
                             )
                )
                .toList();
    }

    // Retrieve admin dashboard statistics
    @Override
    public AdminDashboardDTO getDashboardData() {

        long totalUsers =
                userRepository.countUsersByRole(Role.CUSTOMER);

        long activeUsers =
                userRepository.countActiveUsers(Role.CUSTOMER);

        long inactiveUsers =
                userRepository.countInactiveUsers(Role.CUSTOMER);

        long pendingShopkeepers =
                shopKeeperRepository.countShopkeepersByStatus(
                        VerificationStatus.PENDING);

        return new AdminDashboardDTO(
                totalUsers,
                activeUsers,
                inactiveUsers,
                pendingShopkeepers
        );
    }

	@Override
    @Transactional
	public void deactivateUser(Long id) {		
		LoginDetails user = userRepository.findById(id)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "User not found with id: " + id
	                )
	            );
	    user.setActive(false);
	    userRepository.save(user);		
	}
	
	
	@Override
    @Transactional
	public void activateUser(Long id) {		
		LoginDetails user = userRepository.findById(id)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "User not found with id: " + id
	                )
	            );
	    user.setActive(true);
	    userRepository.save(user);		
	}

	@Override
	public List<AdminUserDTO> getAllActiveUsers() {
		
		return userRepository.findByIsActiveTrue()
                .stream()
                .map(user ->                              
                new AdminUserDTO(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole(),
                        user.isActive()
                             )
                )
                .toList();
	}
	
	
	@Override
	public List<AdminUserDTO> getAllIactiveUsers() {
		
		return userRepository.findByIsActiveFalse()
                .stream()
                .map(user ->                              
                new AdminUserDTO(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole(),
                        user.isActive()
                             )
                )
                .toList();
	}     
	
	
	
	 @Override
     @Transactional()
     public void registerAdmin(
    		 String fullName,
             String email,
             String phone,
             String password
             ){ 
		 
		 if(userRepository.findByEmail(email).isPresent()) {
			 throw new DuplicateResourceException(
				        "Email already registered: " + email
				    );
		 }
    	 
    	 LoginDetails user = new LoginDetails();
 		
 		user.setFullName(fullName);
 		user.setEmail(email);
 		user.setPassword(password);
 		user.setPhone(phone);
 		user.setRole(Role.ADMIN);
 		user.setActive(true);   	 
    	 
    	 userRepository.save(user);
     }

	 @Override
	 public LoginDetailsShopkeer getShopKeeperDetail(Long id) {
		 LoginDetailsShopkeer shopkeeper =
				 shopKeeperRepository.findById(id)
			        .orElseThrow(() ->
			            new ResourceNotFoundException("Shopkeeper not found")
			        );
		return shopkeeper;
	 }
       
}
