
package com.campaigniq.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.campaigniq.CampaignStatus;
import com.campaigniq.UserRole;
import com.campaigniq.dto.DashboardResponse;
import com.campaigniq.entity.AppUser;
import com.campaigniq.repository.AppUserRepository;
import com.campaigniq.repository.CampaignRepository;

@Service
public class DashboardService {

    private final CampaignRepository campaignRepository;
    private final AppUserRepository appUserRepository;

    public DashboardService(
            CampaignRepository campaignRepository,
            AppUserRepository appUserRepository) {

        this.campaignRepository = campaignRepository;
        this.appUserRepository = appUserRepository;
    }

    public DashboardResponse getDashboardStatistics(String username) {

        AppUser currentUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + username));

        Long userId = currentUser.getRole() == UserRole.ADMIN
                ? null
                : currentUser.getId();

        DashboardResponse response = new DashboardResponse();

        response.setTotalCampaigns(
                campaignRepository.countDashboardCampaigns(userId));

        response.setActiveCampaigns(
                campaignRepository.countDashboardCampaignsByStatus(
                        CampaignStatus.ACTIVE, userId));

        response.setPausedCampaigns(
                campaignRepository.countDashboardCampaignsByStatus(
                        CampaignStatus.PAUSED, userId));

        response.setCompletedCampaigns(
                campaignRepository.countDashboardCampaignsByStatus(
                        CampaignStatus.COMPLETED, userId));

        response.setCancelledCampaigns(
                campaignRepository.countDashboardCampaignsByStatus(
                        CampaignStatus.CANCELLED, userId));

        BigDecimal totalBudget =
                campaignRepository.calculateDashboardTotalBudget(userId);

        response.setTotalBudget(
                totalBudget != null ? totalBudget : BigDecimal.ZERO);

        return response;
    }
}
