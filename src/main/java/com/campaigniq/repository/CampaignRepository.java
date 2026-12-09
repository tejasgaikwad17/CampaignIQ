
package com.campaigniq.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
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

//FIND CAMPAIGNS BY OWNER
List<Campaign> findByCreatedBy(AppUser createdBy);

List<Campaign> findByCreatedById(Long userId);
}
                      	 	                                               