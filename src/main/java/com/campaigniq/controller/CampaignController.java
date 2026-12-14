
package com.campaigniq.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.campaigniq.CampaignStatus;
import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;
import com.campaigniq.service.CampaignService;

@RestController
@RequestMapping("/api/campaigns")
@Tag(
    name = "Campaign Management",
    description = "APIs for creating, retrieving, updating, deleting, searching and filtering campaigns"
)
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    // CREATE CAMPAIGN
    @Operation(
        summary = "Create a campaign",
        description = "Creates a new marketing campaign."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Campaign created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid campaign data")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse createCampaign(
            @Valid @RequestBody CampaignRequest campaignRequest) {

        return campaignService.createCampaign(campaignRequest);
    }

    // GET ALL CAMPAIGNS
    @Operation(
        summary = "Get all campaigns",
        description = "Retrieves campaigns accessible to the authenticated user."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Campaigns retrieved successfully")
    })
    @GetMapping
    public List<CampaignResponse> getAllCampaigns() {

        return campaignService.getAllCampaigns();
    }

    // SEARCH CAMPAIGNS
    @Operation(
        summary = "Search campaigns",
        description = "Search campaigns using an optional campaign name and status."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search results retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid campaign status")
    })
    @GetMapping("/search")
    public List<CampaignResponse> searchCampaigns(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CampaignStatus status) {

        return campaignService.searchCampaigns(name, status);
    }

    // GET CAMPAIGN BY ID
    @Operation(
        summary = "Get campaign by ID",
        description = "Retrieves a campaign using its unique ID."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Campaign retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    @GetMapping("/{id:[0-9]+}")
    public CampaignResponse getCampaignById(@PathVariable Long id) {

        return campaignService.getCampaignById(id);
    }

    // UPDATE CAMPAIGN - ADMIN ONLY
    @Operation(
        summary = "Update a campaign",
        description = "Updates an existing campaign using its ID. ADMIN role required."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Campaign updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid campaign data or status transition"),
        @ApiResponse(responseCode = "403", description = "Access denied. ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id:[0-9]+}")
    public CampaignResponse updateCampaign(
            @PathVariable Long id,
            @Valid @RequestBody CampaignRequest campaignRequest) {

        return campaignService.updateCampaign(id, campaignRequest);
    }

    // DELETE CAMPAIGN - ADMIN ONLY
    @Operation(
        summary = "Delete a campaign",
        description = "Deletes an existing campaign using its ID. ADMIN role required."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Campaign deleted successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied. ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    @DeleteMapping("/{id:[0-9]+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCampaign(@PathVariable Long id) {

        campaignService.deleteCampaign(id);
    }

    // FILTER CAMPAIGNS BY STATUS
    @Operation(
        summary = "Filter campaigns by status",
        description = "Retrieves campaigns matching the specified status."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Filtered campaigns retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid campaign status")
    })
    @GetMapping("/filter")
    public List<CampaignResponse> filterCampaignsByStatus(
            @RequestParam CampaignStatus status) {

        return campaignService.filterCampaignsByStatus(status);
    }

    // GET PAGINATED CAMPAIGNS
    @Operation(
        summary = "Get paginated campaigns",
        description = "Retrieves campaigns with pagination, optional filters, and sorting."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Paginated campaigns retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid pagination, sorting, or filter parameters")
    })
    @GetMapping("/page")
    public Page<CampaignResponse> getCampaigns(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        // Validate page number
        if (page < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Page number cannot be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Page size must be between 1 and 100"
            );
        }

        // Validate sorting field
        if (!List.of(
                "id",
                "campaignName",
                "budget",
                "startDate",
                "endDate",
                "status"
        ).contains(sortBy)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid sort field: " + sortBy
            );
        }

        // Validate sorting direction
        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid sorting direction. Allowed values: asc, desc"
            );
        }

        // Create sorting
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        // Create pagination
        Pageable pageable = PageRequest.of(page, size, sort);

        return campaignService.searchCampaigns(name, status, pageable);
    }
}
