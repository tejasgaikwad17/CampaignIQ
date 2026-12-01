
package com.campaigniq.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.campaigniq.CampaignStatus;
import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;
import com.campaigniq.service.CampaignService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

class CampaignControllerTest {

    @Mock
    private CampaignService campaignService;

    @InjectMocks
    private CampaignController campaignController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockMvc = MockMvcBuilders
                .standaloneSetup(campaignController)
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private CampaignRequest createRequest() {
        CampaignRequest request = new CampaignRequest();

        request.setCampaignName("Summer Sale 2026");
        request.setDescription("Summer promotional campaign");
        request.setBudget(new BigDecimal("85000"));
        request.setStartDate(LocalDate.of(2026, 11, 10));
        request.setEndDate(LocalDate.of(2026, 11, 30));
        request.setStatus(CampaignStatus.ACTIVE);

        return request;
    }

    private CampaignResponse createResponse() {
        CampaignResponse response = new CampaignResponse();

        response.setId(1L);
        response.setCampaignName("Summer Sale 2026");
        response.setDescription("Summer promotional campaign");
        response.setBudget(new BigDecimal("85000"));
        response.setStartDate(LocalDate.of(2026, 11, 10));
        response.setEndDate(LocalDate.of(2026, 11, 30));
        response.setStatus(CampaignStatus.ACTIVE);

        return response;
    }

    // 1. Test create campaign
    @Test
    void testCreateCampaign() throws Exception {

        CampaignRequest request = createRequest();
        CampaignResponse response = createResponse();

        when(campaignService.createCampaign(any(CampaignRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.campaignName").value("Summer Sale 2026"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    // 2. Test get all campaigns
    @Test
    void testGetAllCampaigns() throws Exception {

        CampaignResponse response = createResponse();

        when(campaignService.getAllCampaigns())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].campaignName").value("Summer Sale 2026"));
    }

    // 3. Test get campaign by ID
    @Test
    void testGetCampaignById() throws Exception {

        CampaignResponse response = createResponse();

        when(campaignService.getCampaignById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/campaigns/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.campaignName").value("Summer Sale 2026"));
    }

    // 4. Test update campaign
    @Test
    void testUpdateCampaign() throws Exception {

        CampaignRequest request = createRequest();
        CampaignResponse response = createResponse();

        response.setBudget(new BigDecimal("95000"));

        when(campaignService.updateCampaign(eq(1L), any(CampaignRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/campaigns/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(95000));
    }

    // 5. Test delete campaign
    @Test
    void testDeleteCampaign() throws Exception {

        doNothing().when(campaignService).deleteCampaign(1L);

        mockMvc.perform(delete("/api/campaigns/1"))
                .andExpect(status().isNoContent());

        verify(campaignService).deleteCampaign(1L);
    }

    // 6. Test search campaigns
    @Test
    void testSearchCampaigns() throws Exception {

        CampaignResponse response = createResponse();

        when(campaignService.searchCampaigns("Summer", CampaignStatus.ACTIVE))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/campaigns/search")
                .param("name", "Summer")
                .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].campaignName").value("Summer Sale 2026"));
    }

    // 7. Test filter campaigns by status
    @Test
    void testFilterCampaignsByStatus() throws Exception {

        CampaignResponse response = createResponse();

        when(campaignService.filterCampaignsByStatus(CampaignStatus.ACTIVE))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/campaigns/filter")
                .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    // 8. Test paginated campaigns
    @Test
    void testGetPaginatedCampaigns() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "budget")
                .param("direction", "desc"))
                .andExpect(status().isOk());

        verify(campaignService).searchCampaigns(
                isNull(),
                isNull(),
                any(org.springframework.data.domain.Pageable.class));
    }

    // 9. Test pagination with search filters
    @Test
    void testPaginatedCampaignSearch() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("name", "Summer")
                .param("status", "ACTIVE")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "budget")
                .param("direction", "desc"))
                .andExpect(status().isOk());

        verify(campaignService).searchCampaigns(
                eq("Summer"),
                eq(CampaignStatus.ACTIVE),
                any(org.springframework.data.domain.Pageable.class));
    }

    // 10. Test invalid pagination direction
    @Test
    void testInvalidSortingDirection() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("direction", "wrong"))
                .andExpect(status().isBadRequest());
    }

    // 11. Test invalid page number
    @Test
    void testInvalidPageNumber() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    // 12. Test invalid page size
    @Test
    void testInvalidPageSize() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    // 13. Test invalid sorting field
    @Test
    void testInvalidSortingField() throws Exception {

        mockMvc.perform(get("/api/campaigns/page")
                .param("sortBy", "wrongField"))
                .andExpect(status().isBadRequest());
    }
}
