package com.retailconnect.entity;

import java.time.LocalDateTime;

import com.retailconnect.enums.VerificationStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "shopkeeper_verification")
public class LoginDetailsShopkeer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String shopName;
    
    
    private String shopAddress;
    
    @NonNull
	@Enumerated(EnumType.STRING)
	private VerificationStatus status = VerificationStatus.PENDING;;

	private LocalDateTime verifiedAt;
	
	@OneToOne
	@JoinColumn(name = "user_id", unique = true)
	@MapsId
	private LoginDetails user;
	
	 private String remarks;
	 
    private String shopImageUrl;


    private String verificationMessage;
}