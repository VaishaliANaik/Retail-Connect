package com.retailconnect.service;

import java.io.IOException;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.retailconnect.entity.LoginDetails;
import com.retailconnect.entity.LoginDetailsShopkeer;
import com.retailconnect.enums.Role;

public interface UserService {

	
	public Optional<LoginDetails> getUsersByEmail(String email);
	
	public void registerCustomer(
			String fullName,
            String email,
            String phone,
            String password,
            Role role
            );
	
	public void saveShopKeeperUser(LoginDetails user, LoginDetailsShopkeer shop);
	
	public void registerShopkeeper(
			String fullName,
            String email,
            String phone,
            String password,
            Role role,
            String shopName,
            MultipartFile shopImage
			) throws IOException;
	
}
