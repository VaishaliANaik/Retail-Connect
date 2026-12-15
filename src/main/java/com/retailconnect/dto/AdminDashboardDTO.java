package com.retailconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardDTO {

    private long totalUsers;

    private long activeUsers;

    private long inactiveUsers;

    private long pendingShopkeepers;
}