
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
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.http.MediaType;

import jakarta.persistence.EntityManager;

import com.jayway.jsonpath.JsonPath;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.junit.jupiter.api.BeforeEach;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "integrationuser", roles = {"USER"})
class CampaignIntegrationTest {

    @Autowired
    private CampaignRepository campaignRepository;
    
    @Autowired
    private MockMvc mockMvc;
    
    
    @Autowired
    private EntityManager entityManager;
    
    @Autowired
    private WebApplicationContext context;
    
    @BeforeEach
    void setupMockMvc() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .defaultRequest(
                    get("/")
                        .with(user("integrationuser").roles("USER"))
                )
                .build();
        // Clean existing campaign data before each test
        campaignRepository.deleteAll();
        entityManager.flush();
    }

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
    
 // 10. Test updating a campaign through the API
    @Test
    void testUpdateCampaignThroughAPI() throws Exception {

        // First create a campaign in the database
        Campaign campaign = new Campaign();

        campaign.setCampaignName("Original API Campaign");
        campaign.setDescription("Original description");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);

        Long campaignId = savedCampaign.getId();

        // Prepare updated JSON
        String updatedJson = """
                {
                    "campaignName": "Updated API Campaign",
                    "description": "Updated campaign description",
                    "budget": 85000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        // Send PUT request
        mockMvc.perform(
                put("/api/campaigns/" + campaignId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedJson)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.campaignName")
                .value("Updated API Campaign"))
        .andExpect(jsonPath("$.budget").value(85000));

        // Verify updated data in database
        Campaign updatedCampaign = campaignRepository
                .findById(campaignId)
                .orElseThrow();

        assertEquals("Updated API Campaign",
                updatedCampaign.getCampaignName());

        assertEquals(new BigDecimal("85000"),
                updatedCampaign.getBudget());
    }

 // 9. Test creating and retrieving a campaign through the API
    @Test
    void testCreateAndGetCampaignThroughAPI() throws Exception {

        String requestJson = """
                {
                    "campaignName": "API Integration Test Campaign",
                    "description": "Testing complete API integration",
                    "budget": 100000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        // Send POST request
        String response = mockMvc.perform(
                post("/api/campaigns")
                		.contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        )
        		.andExpect(jsonPath("$.campaignName")
        		        .value("API Integration Test Campaign"))
        		.andExpect(jsonPath("$.id").isNumber())
        		.andReturn()
        .getResponse()
        .getContentAsString();

     // Extract generated campaign ID
        Long campaignId = ((Number) JsonPath.read(response, "$.id")).longValue();

        // Send GET request
        mockMvc.perform(
                get("/api/campaigns/" + campaignId)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(campaignId))
        .andExpect(jsonPath("$.campaignName")
                .value("API Integration Test Campaign"))
        .andExpect(jsonPath("$.budget").value(100000));
    }
    
 // 11. Test deleting a campaign through the API
    @Test
    void testDeleteCampaignThroughAPI() throws Exception {

        // Create a campaign
        Campaign campaign = new Campaign();
        campaign.setCampaignName("Delete API Test Campaign");
        campaign.setDescription("Testing campaign deletion through API");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);
        Long campaignId = savedCampaign.getId();

        // Delete campaign through API
        mockMvc.perform(
                delete("/api/campaigns/" + campaignId)
        )
        .andExpect(status().isNoContent());

        // Verify campaign is deleted from database
        assertFalse(campaignRepository.existsById(campaignId));
    }
    
 // 12. Test campaign validation through the API
    @Test
    void testInvalidCampaignThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "",
                    "description": "Testing campaign validation",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
 // 13. Test retrieving a non-existing campaign through the API
    @Test
    void testGetNonExistingCampaignThroughAPI() throws Exception {

        Long invalidCampaignId = 999999L;

        mockMvc.perform(
                get("/api/campaigns/" + invalidCampaignId)
        )
        .andExpect(status().isNotFound());

    }
    
 // 14. Test preventing status change from COMPLETED to ACTIVE
    @Test
    void testCompletedCampaignStatusChangeThroughAPI() throws Exception {

        // Create a completed campaign
        Campaign campaign = new Campaign();
        campaign.setCampaignName("Completed Campaign Test");
        campaign.setDescription("Testing completed campaign status");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.COMPLETED);

        Campaign savedCampaign = campaignRepository.save(campaign);
        Long campaignId = savedCampaign.getId();

        // Try changing status to ACTIVE
        String updatedJson = """
                {
                    "campaignName": "Completed Campaign Test",
                    "description": "Testing completed campaign status",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                put("/api/campaigns/" + campaignId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedJson)
        )
        .andExpect(status().isBadRequest());

        // Verify status remains COMPLETED
        Campaign unchangedCampaign = campaignRepository
                .findById(campaignId)
                .orElseThrow();

        assertEquals(CampaignStatus.COMPLETED,
                unchangedCampaign.getStatus());
    }
    
 // 15. Test campaign pagination through the API
    @Test
    void testCampaignPaginationThroughAPI() throws Exception {

        // Create 3 campaigns
        for (int i = 1; i <= 3; i++) {

            Campaign campaign = new Campaign();
            campaign.setCampaignName("Pagination Test Campaign " + i);
            campaign.setDescription("Testing pagination");
            campaign.setBudget(new BigDecimal("50000"));
            campaign.setStartDate(LocalDate.of(2026, 11, 10));
            campaign.setEndDate(LocalDate.of(2026, 11, 30));
            campaign.setStatus(CampaignStatus.ACTIVE);

            campaignRepository.save(campaign);
        }

        // Request the first page with 2 records
        mockMvc.perform(
                get("/api/campaigns/page")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "id")
                        .param("direction", "asc")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(2))
        .andExpect(jsonPath("$.totalElements").value(3))
        .andExpect(jsonPath("$.totalPages").value(2))
        .andExpect(jsonPath("$.number").value(0));
    }
    
 // 16. Test filtering campaigns by status through the API
    @Test
    void testFilterCampaignsByStatusThroughAPI() throws Exception {

        // Create ACTIVE campaign
        Campaign activeCampaign = new Campaign();
        activeCampaign.setCampaignName("Active Filter Test");
        activeCampaign.setDescription("Testing active filter");
        activeCampaign.setBudget(new BigDecimal("50000"));
        activeCampaign.setStartDate(LocalDate.of(2026, 11, 10));
        activeCampaign.setEndDate(LocalDate.of(2026, 11, 30));
        activeCampaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(activeCampaign);

        // Create PAUSED campaign
        Campaign pausedCampaign = new Campaign();
        pausedCampaign.setCampaignName("Paused Filter Test");
        pausedCampaign.setDescription("Testing paused filter");
        pausedCampaign.setBudget(new BigDecimal("60000"));
        pausedCampaign.setStartDate(LocalDate.of(2026, 11, 10));
        pausedCampaign.setEndDate(LocalDate.of(2026, 11, 30));
        pausedCampaign.setStatus(CampaignStatus.PAUSED);

        campaignRepository.save(pausedCampaign);

        // Request only ACTIVE campaigns
        mockMvc.perform(
                get("/api/campaigns/filter")
                        .param("status", "ACTIVE")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].campaignName")
                .value("Active Filter Test"))
        .andExpect(jsonPath("$[0].status")
                .value("ACTIVE"));
    }
    
 // 17. Test searching campaigns by name and status through API
    @Test
    void testSearchCampaignByNameAndStatusThroughAPI() throws Exception {

        // Create matching campaign
        Campaign matchingCampaign = new Campaign();
        matchingCampaign.setCampaignName("Summer Sale Campaign");
        matchingCampaign.setDescription("Summer marketing campaign");
        matchingCampaign.setBudget(new BigDecimal("80000"));
        matchingCampaign.setStartDate(LocalDate.of(2026, 11, 10));
        matchingCampaign.setEndDate(LocalDate.of(2026, 11, 30));
        matchingCampaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(matchingCampaign);

        // Create campaign with matching name but different status
        Campaign pausedCampaign = new Campaign();
        pausedCampaign.setCampaignName("Summer Festival Campaign");
        pausedCampaign.setDescription("Paused summer campaign");
        pausedCampaign.setBudget(new BigDecimal("60000"));
        pausedCampaign.setStartDate(LocalDate.of(2026, 11, 10));
        pausedCampaign.setEndDate(LocalDate.of(2026, 11, 30));
        pausedCampaign.setStatus(CampaignStatus.PAUSED);

        campaignRepository.save(pausedCampaign);

        // Search by name and status
        mockMvc.perform(
                get("/api/campaigns/search")
                        .param("name", "Summer")
                        .param("status", "ACTIVE")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].campaignName")
                .value("Summer Sale Campaign"))
        .andExpect(jsonPath("$[0].status")
                .value("ACTIVE"));
    }
    
 // 18. Test invalid campaign dates through API
    @Test
    void testInvalidCampaignDatesThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Invalid Date Campaign",
                    "description": "Testing date validation",
                    "budget": 50000,
                    "startDate": "2026-11-30",
                    "endDate": "2026-11-10",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

        // Verify that invalid campaign was not saved
        assertFalse(campaignRepository
                .existsByCampaignName("Invalid Date Campaign"));
    }
    
 // 19. Test negative campaign budget through API
    @Test
    void testInvalidCampaignBudgetThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Negative Budget Campaign",
                    "description": "Testing budget validation",
                    "budget": -5000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

        // Verify invalid campaign was not saved
        assertFalse(campaignRepository
                .existsByCampaignName("Negative Budget Campaign"));
    }
    
    
 // 20. Test zero campaign budget through API
    @Test
    void testZeroCampaignBudgetThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Zero Budget Campaign",
                    "description": "Testing zero budget validation",
                    "budget": 0,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

        // Verify invalid campaign was not saved
        assertFalse(campaignRepository
                .existsByCampaignName("Zero Budget Campaign"));
    }	
    
    
 // 21. Test missing campaign name through API
    @Test
    void testMissingCampaignNameThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "description": "Testing missing campaign name",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
        	    post("/api/campaigns")
        	        .with(user("integrationuser").roles("USER"))
        	        .contentType(MediaType.APPLICATION_JSON)
        	        .content(invalidJson)
        	)
        .andExpect(status().isBadRequest());

    }
    
 // 22. Test missing campaign description through API
    @Test
    void testMissingCampaignDescriptionThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Missing Description Campaign",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
 // 23. Test missing campaign budget through API
    @Test
    void testMissingCampaignBudgetThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Missing Budget Campaign",
                    "description": "Testing missing budget validation",
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
    
 // 24. Test missing campaign start date through API
    @Test
    void testMissingCampaignStartDateThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Missing Start Date Campaign",
                    "description": "Testing missing start date validation",
                    "budget": 50000,
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
 // 25. Test missing campaign end date through API
    @Test
    void testMissingCampaignEndDateThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Missing End Date Campaign",
                    "description": "Testing missing end date validation",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .with(user("integrationuser").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
 // 26. Test missing campaign status through API
    @Test
    void testMissingCampaignStatusThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Missing Status Campaign",
                    "description": "Testing missing status validation",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }
    
 // 27. Test invalid campaign status through API
    @Test
    void testInvalidCampaignStatusThroughAPI() throws Exception {

        String invalidJson = """
                {
                    "campaignName": "Invalid Status Campaign",
                    "description": "Testing invalid status validation",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "RUNNING"
                }
                """;

        mockMvc.perform(
                post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

    }

 // 28. Test case-insensitive campaign search through API
    @Test
    void testCaseInsensitiveCampaignSearchThroughAPI() throws Exception {

        Campaign campaign = new Campaign();
        campaign.setCampaignName("Summer Marketing Campaign");
        campaign.setDescription("Testing case-insensitive search");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign);

        // Search using lowercase letters
        mockMvc.perform(
                get("/api/campaigns/search")
                        .param("name", "summer")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].campaignName")
                .value("Summer Marketing Campaign"));
    }
    
 // 29. Test campaign sorting through API
    @Test
    void testCampaignSortingThroughAPI() throws Exception {

        // Create campaign with budget 30000
        Campaign campaign1 = new Campaign();
        campaign1.setCampaignName("Sorting Test - Low Budget Campaign");
        campaign1.setDescription("Testing sorting");
        campaign1.setBudget(new BigDecimal("30000"));
        campaign1.setStartDate(LocalDate.of(2026, 11, 10));
        campaign1.setEndDate(LocalDate.of(2026, 11, 30));
        campaign1.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign1);

        // Create campaign with budget 90000
        Campaign campaign2 = new Campaign();
        campaign2.setCampaignName("Sorting Test - High Budget Campaign");
        campaign2.setDescription("Testing sorting");
        campaign2.setBudget(new BigDecimal("90000"));
        campaign2.setStartDate(LocalDate.of(2026, 11, 10));
        campaign2.setEndDate(LocalDate.of(2026, 11, 30));
        campaign2.setStatus(CampaignStatus.ACTIVE);

        campaignRepository.save(campaign2);

        // Request campaigns sorted by budget descending
        mockMvc.perform(
        	    get("/api/campaigns/page")
        	        .with(user("integrationuser").roles("USER"))
        	        .param("name", "Sorting Test")
        	        .param("page", "0")
        	        .param("size", "5")
        	        .param("sortBy", "budget")
        	        .param("direction", "desc")
        	)
        .andExpect(status().isOk())
        .andDo(print())
        .andExpect(jsonPath("$.content.length()").value(2))
        .andExpect(jsonPath("$.content[0].campaignName")
                .value("Sorting Test - High Budget Campaign"))
        .andExpect(jsonPath("$.content[0].budget").value(90000))
        .andExpect(jsonPath("$.content[1].campaignName")
                .value("Sorting Test - Low Budget Campaign"))
        .andExpect(jsonPath("$.content[1].budget").value(30000));
    }
    
 // 30. Test invalid pagination parameters through API
    @Test
    void testInvalidPaginationThroughAPI() throws Exception {

        mockMvc.perform(
                get("/api/campaigns/page")
                        .param("page", "-1")
                        .param("size", "5")
        )
        .andExpect(status().isBadRequest());

    }
    
 // 31. Test invalid page size through API
    @Test
    void testInvalidPageSizeThroughAPI() throws Exception {

        mockMvc.perform(
                get("/api/campaigns/page")
                        .param("page", "0")
                        .param("size", "101")
        )
        .andExpect(status().isBadRequest());

    }
    
 // 32. Test invalid sort direction through API
    @Test
    void testInvalidSortDirectionThroughAPI() throws Exception {

        mockMvc.perform(
                get("/api/campaigns/page")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "wrong")
        )
        .andExpect(status().isBadRequest());

    }
    
 // 33. Test invalid sort field through API
    @Test
    void testInvalidSortFieldThroughAPI() throws Exception {

        mockMvc.perform(
                get("/api/campaigns/page")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "invalidField")
                        .param("direction", "asc")
        )
        .andExpect(status().isBadRequest());

    }
    
 // 34. Test updating campaign with invalid budget through API
    @Test
    void testUpdateCampaignWithInvalidBudgetThroughAPI() throws Exception {

        // Create a valid campaign
        Campaign campaign = new Campaign();
        campaign.setCampaignName("Budget Update Test");
        campaign.setDescription("Testing invalid budget update");
        campaign.setBudget(new BigDecimal("50000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.ACTIVE);

        Campaign savedCampaign = campaignRepository.save(campaign);
        Long campaignId = savedCampaign.getId();

        // Try updating with a negative budget
        String invalidJson = """
                {
                    "campaignName": "Budget Update Test",
                    "description": "Testing invalid budget update",
                    "budget": -10000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                put("/api/campaigns/" + campaignId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
        )
        .andExpect(status().isBadRequest());

        // Verify original budget remains unchanged
        Campaign unchangedCampaign = campaignRepository
                .findById(campaignId)
                .orElseThrow();

        assertEquals(new BigDecimal("50000"),
                unchangedCampaign.getBudget());
    }
    
 // 35. Test updating a non-existing campaign through API
    @Test
    void testUpdateNonExistingCampaignThroughAPI() throws Exception {

        String campaignJson = """
                {
                    "campaignName": "Non Existing Campaign",
                    "description": "Testing update for missing campaign",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                put("/api/campaigns/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(campaignJson)
        )
        .andExpect(status().isNotFound());

    }
    
 // 36. Test deleting a non-existing campaign through API
    @Test
    void testDeleteNonExistingCampaignThroughAPI() throws Exception {

        mockMvc.perform(
                delete("/api/campaigns/999999")
        )
        .andExpect(status().isNotFound());

    }
    
 // 37. Test preventing status change from CANCELLED to ACTIVE
    @Test
    void testCancelledCampaignCannotBeReactivatedThroughAPI() throws Exception {

        // Create a CANCELLED campaign
        Campaign campaign = new Campaign();
        campaign.setCampaignName("Cancelled Campaign Test");
        campaign.setDescription("Testing cancelled campaign rule");
        campaign.setBudget(new BigDecimal("40000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.CANCELLED);

        Campaign savedCampaign = campaignRepository.save(campaign);

        String updateJson = """
                {
                    "campaignName": "Cancelled Campaign Test",
                    "description": "Testing cancelled campaign rule",
                    "budget": 40000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                put("/api/campaigns/" + savedCampaign.getId())
                        .with(user("integrationuser").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson)
        )
        .andExpect(status().isBadRequest());

        // Verify status remains CANCELLED
        Campaign unchangedCampaign = campaignRepository
                .findById(savedCampaign.getId())
                .orElseThrow();

        assertEquals(CampaignStatus.CANCELLED, unchangedCampaign.getStatus());
    }
    
    
 // 38. Test updating details of a CANCELLED campaign
    @Test
    void testUpdateCancelledCampaignWithoutChangingStatus() throws Exception {

        // Create a CANCELLED campaign
        Campaign campaign = new Campaign();
        campaign.setCampaignName("Cancelled Update Test");
        campaign.setDescription("Original description");
        campaign.setBudget(new BigDecimal("40000"));
        campaign.setStartDate(LocalDate.of(2026, 11, 10));
        campaign.setEndDate(LocalDate.of(2026, 11, 30));
        campaign.setStatus(CampaignStatus.CANCELLED);

        Campaign savedCampaign = campaignRepository.save(campaign);

        String updateJson = """
                {
                    "campaignName": "Cancelled Update Test",
                    "description": "Updated description",
                    "budget": 50000,
                    "startDate": "2026-11-10",
                    "endDate": "2026-11-30",
                    "status": "CANCELLED"
                }
                """;

        mockMvc.perform(
        	    put("/api/campaigns/" + savedCampaign.getId())
        	        .with(user("integrationuser").roles("USER"))
        	        .contentType(MediaType.APPLICATION_JSON)
        	        .content(updateJson)
        	)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.description").value("Updated description"))
        .andExpect(jsonPath("$.budget").value(50000))
        .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Verify database values
        Campaign updatedCampaign = campaignRepository
                .findById(savedCampaign.getId())
                .orElseThrow();

        assertEquals(new BigDecimal("50000"), updatedCampaign.getBudget());
        assertEquals(CampaignStatus.CANCELLED, updatedCampaign.getStatus());
    }

}
