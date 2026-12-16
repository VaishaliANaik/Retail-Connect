package com.retailconnect.service;

import java.time.LocalDateTime;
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
                        VerificationStatus.PENDING
                );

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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));

        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void activateUser(Long id) {

        LoginDetails user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));

        user.setActive(true);
        userRepository.save(user);
    }

    @Override
    public List<AdminUserDTO> getAllActiveUsers() {

        return userRepository.findByIsActiveTrue()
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

    @Override
    public List<AdminUserDTO> getAllIactiveUsers() {

        return userRepository.findByIsActiveFalse()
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
       

    // Get pending shopkeepers
    @Override
    public List<LoginDetailsShopkeer> getPendingShopkeepers() {

        return shopKeeperRepository.findByStatus(
                VerificationStatus.PENDING
        );
    }

    // Get all shopkeepers
    @Override
    public List<LoginDetailsShopkeer> getAllShopkeepers() {

        return shopKeeperRepository.findAll();
    }

    // Get one shopkeeper by ID
    @Override
    public LoginDetailsShopkeer getShopkeeperById(Long id) {

        return shopKeeperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shopkeeper not found with id: " + id
                ));
    }

    // Approve shopkeeper
    @Override
    @Transactional
    public void approveShopkeeper(Long id) {

        LoginDetailsShopkeer shopkeeper = getShopkeeperById(id);

        if (shopkeeper.getStatus() != VerificationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending applications can be approved."
            );
        }

        shopkeeper.setStatus(VerificationStatus.APPROVED);
        shopkeeper.setVerifiedAt(LocalDateTime.now());
        shopkeeper.setVerificationMessage(null);

        shopKeeperRepository.save(shopkeeper);
    }

    // Reject shopkeeper
    @Override
    @Transactional
    public void rejectShopkeeper(
            Long id,
            String verificationMessage
    ) {

        LoginDetailsShopkeer shopkeeper = getShopkeeperById(id);

        if (shopkeeper.getStatus() != VerificationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending applications can be rejected."
            );
        }

        shopkeeper.setStatus(VerificationStatus.REJECTED);
        shopkeeper.setVerifiedAt(LocalDateTime.now());
        shopkeeper.setVerificationMessage(verificationMessage);

        shopKeeperRepository.save(shopkeeper);
    }
}
