
package com.retailconnect.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.entity.LoginDetails;
import com.retailconnect.enums.Role;
import com.retailconnect.enums.VerificationStatus;
import com.retailconnect.repository.UserRepository;
import com.retailconnect.repository.ShopKeeperRepository;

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
}
