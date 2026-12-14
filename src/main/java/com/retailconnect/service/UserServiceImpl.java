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
import com.retailconnect.repository.ShopKeeperRepository;
import com.retailconnect.repository.UserRepository;

@Service  //declares a spring bean - B.L @Component)
@Transactional(readOnly = true) // Beigin the Transaction Automatic As we did not given In UserDaoImpl

public class UserServiceImpl implements UserService {
     public UserRepository userDao;
     public ShopKeeperRepository shopKeeperDao;
	
     public UserServiceImpl(UserRepository userDao,ShopKeeperRepository shopKeeperDao ) {
         this.userDao = userDao;
         this.shopKeeperDao = shopKeeperDao;
     }
		
     @Override
 	public Optional<LoginDetails> getUsersByEmail(String email) {
 		
 		return userDao.findByEmail(email);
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
    	 
    	 LoginDetails user = new LoginDetails();
 		
 		user.setFullName(fullName);
 		user.setEmail(email);
 		user.setPassword(password);
 		user.setPhone(phone);
 		user.setRole(role);
 		user.setIsactive(true);
    	 
    	 
    	 userDao.save(user);
     }
     
     
     @Override
     @Transactional()
     public void saveShopKeeperUser(LoginDetails user, LoginDetailsShopkeer shop) {  	 
    	 LoginDetails savedUser = userDao.save(user);

    	 shop.setUser(savedUser);
    	 shopKeeperDao.save(shop);
  	 
     }

	 @Override
	 @Transactional()
	 public void registerShopkeeper (
			 String fullName, 
			 String email, 
			 String phone, 
			 String password, 
			 Role role,
			 String shopName,
		   	MultipartFile shopImage) throws IOException {
		
		 LoginDetails user = new LoginDetails();

	        user.setFullName(fullName);
	        user.setEmail(email);
	        user.setPhone(phone);
	        user.setPassword(password);
	        user.setRole(role);
	        user.setIsactive(true);
	       
	        LoginDetails savedUser = 	 userDao.save(user);
		 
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
	        shop.setVerifiedAt(LocalDateTime.now());
	        shop.setStatus(VerificationStatus.PENDING);
	        
	        shop.setShopImageUrl("/uploads/"+ fileName);
		 
	        shopKeeperDao.save(shop);	
	 }
}
