
package com.campaigniq.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.campaigniq.entity.Campaign;
import com.campaigniq.CampaignStatus;
import com.campaigniq.entity.AppUser;

public interface CampaignRepository extends
        JpaRepository<Campaign, Long>,
        JpaSpecificationExecutor<Campaign> {

    List<Campaign> findByCampaignNameContainingIgnoreCase(String campaignName);

    List<Campaign> findByStatus(CampaignStatus status);

    List<Campaign> findByCampaignNameContainingIgnoreCaseAndStatus(
            String campaignName, CampaignStatus status);

    boolean existsByCampaignName(String campaignName);

    // FIND CAMPAIGNS BY OWNER
    List<Campaign> findByCreatedBy(AppUser createdBy);

    List<Campaign> findByCreatedById(Long userId);

    // DASHBOARD STATISTICS

    @Query("SELECT COUNT(c) FROM Campaign c WHERE (:userId IS NULL OR c.createdBy.id = :userId)")
    long countDashboardCampaigns(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM Campaign c WHERE c.status = :status AND (:userId IS NULL OR c.createdBy.id = :userId)")
    long countDashboardCampaignsByStatus(
            @Param("status") CampaignStatus status,
            @Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(c.budget), 0) FROM Campaign c WHERE (:userId IS NULL OR c.createdBy.id = :userId)")
    BigDecimal calculateDashboardTotalBudget(@Param("userId") Long userId);
}
