package com.retailconnect.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.retailconnect.entity.LoginDetails;
import com.retailconnect.entity.LoginDetailsShopkeer;

public interface ShopKeeperRepository extends JpaRepository<LoginDetailsShopkeer,Long>{

	
		
}