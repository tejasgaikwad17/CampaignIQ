
package com.campaigniq.integration;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.campaigniq.specification.CampaignSpecification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.campaigniq.CampaignStatus;
import com.campaigniq.entity.Campaign;
import com.campaigniq.repository.CampaignRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CampaignIntegrationTest {

    @Autowired
    private CampaignRepository campaignRepository;

    // 1. Test saving a campaign
    @Test
    void testCreateCampaign() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Integration Test Campaign");
        campaign.setDescription("Testing database integration");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);

        assertNotNull(savedCampaign.getId());

        assertEquals(
                "Integration Test Campaign",
                savedCampaign.getCampaignName()
        );
    }

    // 2. Test retrieving a campaign by ID
    @Test
    void testGetCampaignById() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Database Retrieval Test");
        campaign.setDescription("Testing campaign retrieval");
        campaign.setBudget(new BigDecimal("75000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);

        Campaign retrievedCampaign = campaignRepository
                .findById(savedCampaign.getId())
                .orElseThrow();

        assertEquals(
                savedCampaign.getId(),
                retrievedCampaign.getId()
        );

        assertEquals(
                "Database Retrieval Test",
                retrievedCampaign.getCampaignName()
        );
    }
    
 // 3. Test updating a campaign
    @Test
    void testUpdateCampaign() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Original Campaign");
        campaign.setDescription("Original description");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);

        savedCampaign.setCampaignName("Updated Campaign");
        savedCampaign.setBudget(new BigDecimal("75000"));

        campaignRepository.save(savedCampaign);

        Campaign updatedCampaign = campaignRepository
                .findById(savedCampaign.getId())
                .orElseThrow();

        assertEquals("Updated Campaign", updatedCampaign.getCampaignName());

        assertEquals(
                new BigDecimal("75000"),
                updatedCampaign.getBudget()
        );
    }
    
    
 // 4. Test deleting a campaign
    @Test
    void testDeleteCampaign() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Delete Test Campaign");
        campaign.setDescription("Testing campaign deletion");
        campaign.setBudget(new BigDecimal("30000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);

        Long campaignId = savedCampaign.getId();

        campaignRepository.deleteById(campaignId);

        boolean exists = campaignRepository.existsById(campaignId);

        assertFalse(exists);
    }
    
 // 5. Test searching campaigns by name
    @Test
    void testSearchCampaignByName() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Summer Sale Integration Test");
        campaign.setDescription("Testing campaign name search");
        campaign.setBudget(new BigDecimal("60000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign);

        List<Campaign> campaigns =
                campaignRepository.findByCampaignNameContainingIgnoreCase("summer");

        assertFalse(campaigns.isEmpty());

        assertTrue(
                campaigns.stream().anyMatch(
                        c -> c.getCampaignName().equals("Summer Sale Integration Test")
                )
        );
    }
    
 // 6. Test filtering campaigns by status
    @Test
    void testFilterCampaignsByStatus() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Status Filter Integration Test");
        campaign.setDescription("Testing campaign status filter");
        campaign.setBudget(new BigDecimal("45000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign);

        List<Campaign> campaigns =
                campaignRepository.findByStatus(CampaignStatus.ACTIVE);

        assertFalse(campaigns.isEmpty());

        assertTrue(
                campaigns.stream().anyMatch(
                        c -> c.getCampaignName().equals("Status Filter Integration Test")
                )
        );
    }
    
 // 7. Test searching campaigns by name and status
    @Test
    void testSearchCampaignByNameAndStatus() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Winter Marketing Integration Test");
        campaign.setDescription("Testing combined search");
        campaign.setBudget(new BigDecimal("85000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign);

        List<Campaign> campaigns =
                campaignRepository
                        .findByCampaignNameContainingIgnoreCaseAndStatus(
                                "winter",
                                CampaignStatus.ACTIVE
                        );

        assertFalse(campaigns.isEmpty());

        assertTrue(
                campaigns.stream().anyMatch(
                        c -> c.getCampaignName()
                                .equals("Winter Marketing Integration Test")
                )
        );

        assertTrue(
                campaigns.stream().allMatch(
                        c -> c.getStatus() == CampaignStatus.ACTIVE
                )
        );
    }
    
 // 8. Test dynamic search using CampaignSpecification
    @Test
    void testSearchUsingSpecification() {

        Campaign campaign = new Campaign();

        campaign.setCampaignName("Specification Testing Campaign");
        campaign.setDescription("Testing dynamic specifications");
        campaign.setBudget(new BigDecimal("90000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign);

        List<Campaign> campaigns = campaignRepository.findAll(
                CampaignSpecification.hasCampaignName("specification")
                        .and(CampaignSpecification.hasStatus(CampaignStatus.ACTIVE))
        );

        assertFalse(campaigns.isEmpty());

        assertTrue(
                campaigns.stream().anyMatch(
                        c -> c.getCampaignName()
                                .equals("Specification Testing Campaign")
                )
        );

        assertTrue(
                campaigns.stream().allMatch(
                        c -> c.getStatus() == CampaignStatus.ACTIVE
                )
        );
    }
}
