
package com.campaigniq.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.campaigniq.CampaignStatus;
import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;
import com.campaigniq.entity.Campaign;
import com.campaigniq.repository.CampaignRepository;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    // CREATE CAMPAIGN
    public CampaignResponse createCampaign(CampaignRequest campaignRequest) {

        Campaign campaign = new Campaign();

        campaign.setCampaignName(campaignRequest.getCampaignName());
        campaign.setDescription(campaignRequest.getDescription());
        campaign.setBudget(campaignRequest.getBudget());
        campaign.setStartDate(campaignRequest.getStartDate());
        campaign.setEndDate(campaignRequest.getEndDate());
        campaign.setStatus(campaignRequest.getStatus());

        Campaign savedCampaign = campaignRepository.save(campaign);

        return mapToResponse(savedCampaign);
    }

 // GET ALL CAMPAIGNS
    public List<CampaignResponse> getAllCampaigns() {

        List<Campaign> campaigns = campaignRepository.findAll();

        List<CampaignResponse> responses = new ArrayList<>();

        for (Campaign campaign : campaigns) {
            responses.add(mapToResponse(campaign));
        }

        return responses;
    }

    // GET CAMPAIGN BY ID
    public CampaignResponse getCampaignById(Long id) {

        Campaign campaign = campaignRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Campaign not found with the id: " + id
            ));

        return mapToResponse(campaign);
    }

    // UPDATE CAMPAIGN
    public CampaignResponse updateCampaign(
            Long id,
            CampaignRequest campaignRequest) {

        Campaign existingCampaign = campaignRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Campaign not found with the id: " + id
            ));

        // Validate campaign status transition	
        CampaignStatus currentStatus = existingCampaign.getStatus();
        CampaignStatus newStatus = campaignRequest.getStatus();

        if (currentStatus == CampaignStatus.COMPLETED ||
                currentStatus == CampaignStatus.CANCELLED) {

            if (currentStatus != newStatus) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change campaign status from "
                        + currentStatus + " to " + newStatus
                );
            }
        }

        // Update campaign details
        existingCampaign.setCampaignName(campaignRequest.getCampaignName());
        existingCampaign.setDescription(campaignRequest.getDescription());
        existingCampaign.setBudget(campaignRequest.getBudget());
        existingCampaign.setStartDate(campaignRequest.getStartDate());
        existingCampaign.setEndDate(campaignRequest.getEndDate());
        existingCampaign.setStatus(campaignRequest.getStatus());

        Campaign savedCampaign = campaignRepository.save(existingCampaign);

        return mapToResponse(savedCampaign);
    }

    // DELETE CAMPAIGN
    public void deleteCampaign(Long id) {

        Campaign existingCampaign = campaignRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Campaign not found with the id: " + id
            ));

        campaignRepository.delete(existingCampaign);
    }
    
    
 // SEARCH CAMPAIGNS BY NAME
    public List<CampaignResponse> searchCampaigns(String name) {

        List<Campaign> campaigns =
                campaignRepository.findByCampaignNameContainingIgnoreCase(name);

        List<CampaignResponse> responses = new ArrayList<>();

        for (Campaign campaign : campaigns) {
            responses.add(mapToResponse(campaign));
        }

        return responses;
    }



 // FILTER CAMPAIGNS BY STATUS
    public List<CampaignResponse> filterCampaignsByStatus(CampaignStatus status) {

        List<Campaign> campaigns = campaignRepository.findByStatus(status);

        List<CampaignResponse> responses = new ArrayList<>();

        for (Campaign campaign : campaigns) {
            responses.add(mapToResponse(campaign));
        }

        return responses;
    }
    
    
// SEARCH CAMPAIGNS BY NAME AND STATUS
public List<CampaignResponse> searchCampaigns(String name, CampaignStatus status){
	
	List<Campaign> campaigns;
	
	if(name != null && status != null) {
		campaigns = campaignRepository. findByCampaignNameContainingIgnoreCaseAndStatus(name, status);
	}
	else if(name != null) {
		campaigns = campaignRepository. findByCampaignNameContainingIgnoreCase(name);
	}
	else if(status != null) {
		campaigns = campaignRepository.findByStatus(status);
	}
	else {
		campaigns = campaignRepository.findAll();
	}
	
	List<CampaignResponse> responses = new ArrayList<>();
	
	for(Campaign campaign : campaigns) {
		responses.add(mapToResponse(campaign));
	}
	return responses;
}
    
//CONVERT CAMPAIGN ENTITY TO RESPONSE DTO
private CampaignResponse mapToResponse(Campaign campaign) {

 CampaignResponse response = new CampaignResponse();

 response.setId(campaign.getId());
 response.setCampaignName(campaign.getCampaignName());
 response.setDescription(campaign.getDescription());
 response.setBudget(campaign.getBudget());
 response.setStartDate(campaign.getStartDate());
 response.setEndDate(campaign.getEndDate());
 response.setStatus(campaign.getStatus());

 return response;
}

//GET CAMPAIGNS WITH PAGINATION
public Page<CampaignResponse> getCampaigns(Pageable pageable) {

 Page<Campaign> campaigns = campaignRepository.findAll(pageable);
 
 System.out.println("Sorting received: " + pageable.getSort());

 return campaigns.map(this::mapToResponse);
}


}
