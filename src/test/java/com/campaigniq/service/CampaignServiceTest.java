
package com.campaigniq.service;


import java.util.Optional;


import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.campaigniq.CampaignStatus;
import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;
import com.campaigniq.entity.Campaign;
import com.campaigniq.repository.CampaignRepository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import org.junit.jupiter.api.AfterEach;

import com.campaigniq.UserRole;
import com.campaigniq.entity.AppUser;
import com.campaigniq.repository.AppUserRepository;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.mockito.ArgumentMatchers.eq;

class CampaignServiceTest {

    @Mock
    private CampaignRepository campaignRepository;
    
    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private CampaignService campaignService;

    private AppUser currentUser;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        // Create a test user
        currentUser = new AppUser();
        currentUser.setId(1L);
        currentUser.setUsername("testuser");
        currentUser.setRole(UserRole.USER);

        // Mock database user lookup
        when(appUserRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(currentUser));

        // Set authenticated user in Spring Security
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "testuser",
                        "password",
                        java.util.List.of(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        );
    }
    
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createCampaign_ShouldReturnSavedCampaign() {

        // Arrange: Prepare test data
        CampaignRequest request = new CampaignRequest();
        request.setCampaignName("JUnit Test Campaign");
        request.setDescription("Testing campaign creation");
        request.setBudget(new BigDecimal("50000"));
        request.setStartDate(LocalDate.of(2026, 12, 1));
        request.setEndDate(LocalDate.of(2026, 12, 31));
        request.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = new Campaign();
        savedCampaign.setCreatedBy(currentUser);
        savedCampaign.setId(100L);
        savedCampaign.setCampaignName(request.getCampaignName());
        savedCampaign.setDescription(request.getDescription());
        savedCampaign.setBudget(request.getBudget());
        savedCampaign.setStartDate(request.getStartDate());
        savedCampaign.setEndDate(request.getEndDate());
        savedCampaign.setStatus(request.getStatus());

        when(campaignRepository.save(org.mockito.ArgumentMatchers.any(Campaign.class)))
                .thenReturn(savedCampaign);

        // Act: Call the service method
        CampaignResponse response = campaignService.createCampaign(request);

        // Assert: Verify the result
        assertEquals(100L, response.getId());
        assertEquals("JUnit Test Campaign", response.getCampaignName());
        assertEquals(new BigDecimal("50000"), response.getBudget());
        assertEquals(CampaignStatus.ACTIVE, response.getStatus());
    }
    
    

@Test
void getCampaignById_ShouldReturnCampaign() {

    // Arrange: Prepare a sample campaign
    Campaign campaign = new Campaign();
    campaign.setCreatedBy(currentUser);

    campaign.setId(100L);
    campaign.setCampaignName("Summer Marketing Campaign");
    campaign.setDescription("Summer promotional campaign");
    campaign.setBudget(new BigDecimal("75000"));
    campaign.setStartDate(LocalDate.of(2026, 12, 1));
    campaign.setEndDate(LocalDate.of(2026, 12, 31));
    campaign.setStatus(CampaignStatus.ACTIVE);

    // Mock repository response
    when(campaignRepository.findById(100L))
            .thenReturn(Optional.of(campaign));

    // Act: Retrieve campaign using service
    CampaignResponse response = campaignService.getCampaignById(100L);

    // Assert: Verify returned campaign
    assertEquals(100L, response.getId());
    assertEquals("Summer Marketing Campaign", response.getCampaignName());
    assertEquals(new BigDecimal("75000"), response.getBudget());
    assertEquals(CampaignStatus.ACTIVE, response.getStatus());
}


@Test
void getCampaignById_ShouldThrowExceptionWhenCampaignNotFound() {

    // Arrange: Mock a campaign ID that doesn't exist
    when(campaignRepository.findById(999L))
            .thenReturn(Optional.empty());

    // Act and Assert: Verify exception
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> campaignService.getCampaignById(999L)
    );

    // Verify HTTP status is 404
    assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
    );
}



@Test
void updateCampaign_ShouldReturnUpdatedCampaign() {

    // Arrange: Create existing campaign
    Campaign existingCampaign = new Campaign();

    existingCampaign.setId(100L);
    existingCampaign.setCampaignName("Old Campaign Name");
    existingCampaign.setDescription("Old description");
    existingCampaign.setBudget(new BigDecimal("50000"));
    existingCampaign.setStartDate(LocalDate.of(2026, 12, 1));
    existingCampaign.setEndDate(LocalDate.of(2026, 12, 31));
    existingCampaign.setStatus(CampaignStatus.ACTIVE);

    // Prepare updated request
    CampaignRequest request = new CampaignRequest();

    request.setCampaignName("Updated Campaign Name");
    request.setDescription("Updated campaign description");
    request.setBudget(new BigDecimal("80000"));
    request.setStartDate(LocalDate.of(2026, 12, 5));
    request.setEndDate(LocalDate.of(2026, 12, 30));
    request.setStatus(CampaignStatus.ACTIVE);

    // Mock repository responses
    when(campaignRepository.findById(100L))
            .thenReturn(Optional.of(existingCampaign));

    when(campaignRepository.save(any(Campaign.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act: Update campaign
    CampaignResponse response =
            campaignService.updateCampaign(100L, request);

    // Assert: Verify updated values
    assertEquals(100L, response.getId());
    assertEquals("Updated Campaign Name", response.getCampaignName());
    assertEquals("Updated campaign description", response.getDescription());
    assertEquals(new BigDecimal("80000"), response.getBudget());
    assertEquals(CampaignStatus.ACTIVE, response.getStatus());
}



@Test
void updateCampaign_ShouldThrowExceptionWhenCompletedCampaignStatusChanges() {

    // Arrange: Create a completed campaign
    Campaign existingCampaign = new Campaign();

    existingCampaign.setId(100L);
    existingCampaign.setCampaignName("Completed Campaign");
    existingCampaign.setDescription("Campaign already completed");
    existingCampaign.setBudget(new BigDecimal("50000"));
    existingCampaign.setStartDate(LocalDate.of(2026, 12, 1));
    existingCampaign.setEndDate(LocalDate.of(2026, 12, 31));
    existingCampaign.setStatus(CampaignStatus.COMPLETED);

    // Prepare request with a different status
    CampaignRequest request = new CampaignRequest();

    request.setCampaignName("Completed Campaign");
    request.setDescription("Campaign already completed");
    request.setBudget(new BigDecimal("50000"));
    request.setStartDate(LocalDate.of(2026, 12, 1));
    request.setEndDate(LocalDate.of(2026, 12, 31));
    request.setStatus(CampaignStatus.ACTIVE);

    when(campaignRepository.findById(100L))
            .thenReturn(Optional.of(existingCampaign));

    // Act and Assert
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> campaignService.updateCampaign(100L, request)
    );

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
}



@Test
void deleteCampaign_ShouldDeleteExistingCampaign() {

    // Arrange: Create an existing campaign
    Campaign campaign = new Campaign();

    campaign.setId(100L);
    campaign.setCampaignName("Campaign to Delete");
    campaign.setDescription("Testing campaign deletion");
    campaign.setBudget(new BigDecimal("50000"));
    campaign.setStartDate(LocalDate.of(2026, 12, 1));
    campaign.setEndDate(LocalDate.of(2026, 12, 31));
    campaign.setStatus(CampaignStatus.ACTIVE);

    when(campaignRepository.findById(100L))
            .thenReturn(Optional.of(campaign));

    // Act: Delete campaign
    campaignService.deleteCampaign(100L);

    // Assert: Verify repository delete was called
    verify(campaignRepository).delete(campaign);
}



@Test
void deleteCampaign_ShouldThrowExceptionWhenCampaignNotFound() {

    // Arrange: Campaign ID does not exist
    when(campaignRepository.findById(999L))
            .thenReturn(Optional.empty());

    // Act and Assert
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> campaignService.deleteCampaign(999L)
    );

    // Verify HTTP status
    assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
    );

    // Verify delete was never called
    verify(campaignRepository, never()).delete(any(Campaign.class));
}


@Test
void filterCampaignsByStatus_ShouldReturnMatchingCampaigns() {

    Campaign campaign1 = new Campaign();
    campaign1.setId(1L);
    campaign1.setCampaignName("Summer Campaign");
    campaign1.setStatus(CampaignStatus.ACTIVE);
    campaign1.setCreatedBy(currentUser);

    Campaign campaign2 = new Campaign();
    campaign2.setId(2L);
    campaign2.setCampaignName("Winter Campaign");
    campaign2.setStatus(CampaignStatus.ACTIVE);
    campaign2.setCreatedBy(currentUser);

    when(campaignRepository.findAll(any(Specification.class)))
            .thenReturn(List.of(campaign1, campaign2));

    List<CampaignResponse> responses =
            campaignService.filterCampaignsByStatus(CampaignStatus.ACTIVE);

    assertEquals(2, responses.size());
    assertEquals("Summer Campaign", responses.get(0).getCampaignName());
    assertEquals("Winter Campaign", responses.get(1).getCampaignName());
    assertEquals(CampaignStatus.ACTIVE, responses.get(0).getStatus());
    assertEquals(CampaignStatus.ACTIVE, responses.get(1).getStatus());
}



@Test
void searchCampaigns_ShouldReturnMatchingCampaignsByNameAndStatus() {

    Campaign campaign = new Campaign();
    campaign.setId(1L);
    campaign.setCampaignName("Summer Marketing Campaign");
    campaign.setDescription("Summer promotional campaign");
    campaign.setBudget(new BigDecimal("85000"));
    campaign.setStartDate(LocalDate.of(2026, 12, 1));
    campaign.setEndDate(LocalDate.of(2026, 12, 31));
    campaign.setStatus(CampaignStatus.ACTIVE);
    campaign.setCreatedBy(currentUser);

    when(campaignRepository.findAll(any(Specification.class)))
            .thenReturn(List.of(campaign));

    List<CampaignResponse> responses =
            campaignService.searchCampaigns("Summer", CampaignStatus.ACTIVE);

    assertEquals(1, responses.size());
    assertEquals("Summer Marketing Campaign",
            responses.get(0).getCampaignName());
    assertEquals(CampaignStatus.ACTIVE, responses.get(0).getStatus());
}



@Test
void searchCampaigns_ShouldReturnPaginatedAndSortedResults() {

    // Arrange: Create a campaign
    Campaign campaign = new Campaign();

    campaign.setId(1L);
    campaign.setCampaignName("Summer Marketing Campaign");
    campaign.setDescription("Summer promotional campaign");
    campaign.setBudget(new BigDecimal("85000"));
    campaign.setStartDate(LocalDate.of(2026, 12, 1));
    campaign.setEndDate(LocalDate.of(2026, 12, 31));
    campaign.setStatus(CampaignStatus.ACTIVE);

    List<Campaign> campaigns = List.of(campaign);

    Pageable pageable = PageRequest.of(
            0,
            5,
            Sort.by("budget").descending()
    );

    Page<Campaign> campaignPage =
            new PageImpl<>(campaigns, pageable, 1);

    // Mock repository response
    when(campaignRepository.findAll(
            org.mockito.ArgumentMatchers
                    .<Specification<Campaign>>any(),
            org.mockito.ArgumentMatchers.eq(pageable)
    )).thenReturn(campaignPage);

    // Act: Search with filters and pagination
    Page<CampaignResponse> response =
            campaignService.searchCampaigns(
                    "Summer",
                    CampaignStatus.ACTIVE,
                    pageable
            );

    // Assert: Verify pagination and campaign data
    assertEquals(1, response.getTotalElements());
    assertEquals(1, response.getContent().size());
    assertEquals(0, response.getNumber());
    assertEquals(5, response.getSize());
    assertEquals("Summer Marketing Campaign",
            response.getContent().get(0).getCampaignName());
    assertEquals(CampaignStatus.ACTIVE,
            response.getContent().get(0).getStatus());
}



@Test
void searchCampaigns_ShouldReturnAllCampaignsWhenNoFiltersProvided() {

    Campaign campaign = new Campaign();
    campaign.setId(1L);
    campaign.setCampaignName("Winter Marketing Campaign");
    campaign.setStatus(CampaignStatus.ACTIVE);
    campaign.setCreatedBy(currentUser);

    Pageable pageable = PageRequest.of(0, 5);

    Page<Campaign> campaignPage =
            new PageImpl<>(List.of(campaign), pageable, 1);

    when(campaignRepository.findAll(
            any(Specification.class), eq(pageable)))
            .thenReturn(campaignPage);

    Page<CampaignResponse> response =
            campaignService.searchCampaigns(null, null, pageable);

    assertEquals(1, response.getTotalElements());
    assertEquals("Winter Marketing Campaign",
            response.getContent().get(0).getCampaignName());
}


@Test
void searchCampaigns_ShouldReturnResultsWhenOnlyNameProvided() {

    // Arrange: Create a matching campaign
    Campaign campaign = new Campaign();

    campaign.setId(1L);
    campaign.setCampaignName("Summer Marketing Campaign");
    campaign.setDescription("Summer promotional campaign");
    campaign.setBudget(new BigDecimal("85000"));
    campaign.setStartDate(LocalDate.of(2026, 12, 1));
    campaign.setEndDate(LocalDate.of(2026, 12, 31));
    campaign.setStatus(CampaignStatus.ACTIVE);

    Pageable pageable = PageRequest.of(0, 5);

    Page<Campaign> campaignPage =
            new PageImpl<>(List.of(campaign), pageable, 1);

    // Mock repository response
    when(campaignRepository.findAll(
            org.mockito.ArgumentMatchers
                    .<Specification<Campaign>>any(),
            org.mockito.ArgumentMatchers.eq(pageable)
    )).thenReturn(campaignPage);

    // Act: Search using campaign name only
    Page<CampaignResponse> response =
            campaignService.searchCampaigns("Summer", null, pageable);

    // Assert
    assertEquals(1, response.getTotalElements());
    assertEquals("Summer Marketing Campaign",
            response.getContent().get(0).getCampaignName());
    assertEquals(CampaignStatus.ACTIVE,
            response.getContent().get(0).getStatus());
}

                                                                                                                                                                                                                        	
}
