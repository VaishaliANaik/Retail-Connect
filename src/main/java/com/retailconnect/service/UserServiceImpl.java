package com.retailconnect.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.retailconnect.entity.LoginDetails;
import com.retailconnect.entity.LoginDetailsShopkeer;
import com.retailconnect.enums.Role;
import com.retailconnect.enums.VerificationStatus;
import com.retailconnect.exception.DuplicateResourceException;
import com.retailconnect.repository.ShopKeeperRepository;
import com.retailconnect.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service  //declares a spring bean - B.L @Component)
@Transactional(readOnly = true) // Beigin the Transaction Automatic As we did not given In UserDaoImpl
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
     public final UserRepository userRepository;
     public  final ShopKeeperRepository shopKeeperRepository;
	
//     public UserServiceImpl(UserRepository userDao,ShopKeeperRepository shopKeeperDao ) {
//         this.userRepository = userDao;
//         this.shopKeeperRepository = shopKeeperDao;
//     }
		
     @Override
 	public Optional<LoginDetails> getUsersByEmail(String email) {
 		
 		return userRepository.findByEmail(email);
     }    
     
     
     @Override
     public LoginDetails login(String email, String password) {

         LoginDetails user = userRepository.findByEmail(email)
                 .orElseThrow(() ->
                     new RuntimeException("Invalid email or password")
                 );

         if (!password.equals(user.getPassword())) {
             throw new RuntimeException("Invalid email or password");
         }

         if (!user.isActive()) {
             throw new RuntimeException("Your account is inactive");
         }


         return user;
     }
     
     
     @Override
     @Transactional()
     public void registerCustomer(
    		 String fullName,
             String email,
             String phone,
             String password,
             Role role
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
 		user.setRole(role);
 		user.setActive(true);
    	 
    	 
    	 userRepository.save(user);
     }
     
     
//     @Override
//     @Transactional()
//     public void saveShopKeeperUser(LoginDetails user, LoginDetailsShopkeer shop) {  	 
//    	 LoginDetails savedUser = userRepository.save(user);
//
//    	 shop.setUser(savedUser);
//    	 shopKeeperRepository.save(shop);
//  	 
//     }

	 @Override
	 @Transactional()
	 public void registerShopkeeper (
			 String fullName, 
			 String email, 
			 String phone, 
			 String password, 
			 Role role,
			 String shopName,
			 String shopAddress,
		   	MultipartFile shopImage) throws IOException {
		
		 if(userRepository.findByEmail(email).isPresent()) {
			 throw new DuplicateResourceException(
				        "Email already registered: " + email
				    );
		 }
		 
		 LoginDetails user = new LoginDetails();

	        user.setFullName(fullName);
	        user.setEmail(email);
	        user.setPhone(phone);
	        user.setPassword(password);
	        user.setRole(role);
	        user.setActive(false);
	       
	        LoginDetails savedUser = 	 userRepository.save(user);
		 
	        String uploadDir = "uploads/";

	        File folder = new File(uploadDir);

	        if (!folder.exists()) {
	            folder.mkdirs();
	        }

	        // 4. Generate a unique file name
	        String fileName = UUID.randomUUID() + ".jpg";
	        
	     // 5. Save actual image in uploads folder
	        Path imagePath = Paths.get(uploadDir + fileName);

	        Files.copy(shopImage.getInputStream(), imagePath);
	        
	        LoginDetailsShopkeer shop = new LoginDetailsShopkeer();
            
	        shop.setShopName(shopName);
	        shop.setUser(savedUser);
	        shop.setVerifiedAt(null);
	        shop.setStatus(VerificationStatus.PENDING);
	        
	        shop.setShopImageUrl("/uploads/"+ fileName);
		 
	        shopKeeperRepository.save(shop);	
	 }
}
