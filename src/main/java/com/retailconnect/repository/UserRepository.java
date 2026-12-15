package com.retailconnect.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.retailconnect.entity.LoginDetails;

public interface UserRepository extends JpaRepository<LoginDetails,Long>{

	Optional<LoginDetails> findByEmail(String email);		
   

}