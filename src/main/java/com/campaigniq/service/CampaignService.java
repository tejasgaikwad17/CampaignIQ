
package com.campaigniq.service;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.campaigniq.CampaignStatus;
import com.campaigniq.UserRole;
import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;
import com.campaigniq.entity.AppUser;
import com.campaigniq.entity.Campaign;
import com.campaigniq.repository.AppUserRepository;
import com.campaigniq.repository.CampaignRepository;
import com.campaigniq.specification.CampaignSpecification;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final AppUserRepository appUserRepository;

    public CampaignService(
            CampaignRepository campaignRepository,
            AppUserRepository appUserRepository) {

        this.campaignRepository = campaignRepository;
        this.appUserRepository = appUserRepository;
    }

    // CREATE CAMPAIGN
    public CampaignResponse createCampaign(CampaignRequest campaignRequest) {

        Campaign campaign = new Campaign();

        campaign.setCreatedBy(getCurrentUser());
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

        AppUser currentUser = getCurrentUser();

        List<Campaign> campaigns;

        if (currentUser.getRole() == UserRole.ADMIN) {
            campaigns = campaignRepository.findAll();
        } else {
            campaigns = campaignRepository.findByCreatedBy(currentUser);
        }

        return campaigns.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CAMPAIGN BY ID
    public CampaignResponse getCampaignById(Long id) {

        AppUser currentUser = getCurrentUser();

        Campaign campaign;

        if (currentUser.getRole() == UserRole.ADMIN) {

            campaign = campaignRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Campaign not found with the id: " + id
                    ));

        } else {

            campaign = campaignRepository.findById(id)
                    .filter(c -> c.getCreatedBy().getId()
                            .equals(currentUser.getId()))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Campaign not found with the id: " + id
                    ));
        }

        return mapToResponse(campaign);
    }

    // UPDATE CAMPAIGN
    @PreAuthorize("hasRole('ADMIN')")
    public CampaignResponse updateCampaign(
            Long id, CampaignRequest campaignRequest) {

        Campaign existingCampaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found with the id: " + id
                ));

        // VALIDATE CAMPAIGN STATUS TRANSITION
        CampaignStatus currentStatus = existingCampaign.getStatus();
        CampaignStatus newStatus = campaignRequest.getStatus();

        if (currentStatus == CampaignStatus.COMPLETED
                || currentStatus == CampaignStatus.CANCELLED) {

            if (currentStatus != newStatus) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot change campaign status from "
                                + currentStatus + " to " + newStatus
                );
            }
        }

        // UPDATE CAMPAIGN DETAILS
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
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCampaign(Long id) {

        Campaign existingCampaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found with the id: " + id
                ));

        campaignRepository.delete(existingCampaign);
    }

    // FILTER CAMPAIGNS BY STATUS
    public List<CampaignResponse> filterCampaignsByStatus(
            CampaignStatus status) {

        AppUser currentUser = getCurrentUser();

        Specification<Campaign> specification =
                CampaignSpecification.hasStatus(status);

        Specification<Campaign> ownershipSpecification =
                getOwnershipSpecification(currentUser);

        if (ownershipSpecification != null) {
            specification = specification.and(ownershipSpecification);
        }

        return campaignRepository.findAll(specification)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // SEARCH CAMPAIGNS BY NAME AND STATUS
    public List<CampaignResponse> searchCampaigns(
            String name, CampaignStatus status) {

        AppUser currentUser = getCurrentUser();

        Specification<Campaign> specification = null;

        if (name != null && !name.trim().isEmpty()) {
            specification =
                    CampaignSpecification.hasCampaignName(name.trim());
        }

        if (status != null) {

            Specification<Campaign> statusSpecification =
                    CampaignSpecification.hasStatus(status);

            specification = (specification == null)
                    ? statusSpecification
                    : specification.and(statusSpecification);
        }

        Specification<Campaign> ownershipSpecification =
                getOwnershipSpecification(currentUser);

        if (ownershipSpecification != null) {
            specification = (specification == null)
                    ? ownershipSpecification
                    : specification.and(ownershipSpecification);
        }

        List<Campaign> campaigns = (specification == null)
                ? campaignRepository.findAll()
                : campaignRepository.findAll(specification);

        return campaigns.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // CONVERT CAMPAIGN ENTITY TO RESPONSE DTO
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

    // SEARCH + FILTER + PAGINATION + SORTING
    public Page<CampaignResponse> searchCampaigns(
            String name, CampaignStatus status, Pageable pageable) {

        AppUser currentUser = getCurrentUser();

        Specification<Campaign> specification = null;

        if (name != null && !name.trim().isEmpty()) {
            specification =
                    CampaignSpecification.hasCampaignName(name.trim());
        }

        if (status != null) {

            Specification<Campaign> statusSpecification =
                    CampaignSpecification.hasStatus(status);

            specification = (specification == null)
                    ? statusSpecification
                    : specification.and(statusSpecification);
        }

        Specification<Campaign> ownershipSpecification =
                getOwnershipSpecification(currentUser);

        if (ownershipSpecification != null) {
            specification = (specification == null)
                    ? ownershipSpecification
                    : specification.and(ownershipSpecification);
        }

        Page<Campaign> campaigns = (specification == null)
                ? campaignRepository.findAll(pageable)
                : campaignRepository.findAll(specification, pageable);

        return campaigns.map(this::mapToResponse);
    }

    // GET OWNERSHIP SPECIFICATION
    private Specification<Campaign> getOwnershipSpecification(
            AppUser currentUser) {

        if (currentUser.getRole() == UserRole.ADMIN) {
            return null;
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("createdBy").get("id"),
                        currentUser.getId()
                );
    }

    // GET CURRENTLY AUTHENTICATED USER
    private AppUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        String username = authentication.getName();

        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found: " + username
                ));
    }
}
