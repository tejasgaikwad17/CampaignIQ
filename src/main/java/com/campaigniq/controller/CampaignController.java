
package com.campaigniq.controller;

import java.util.List;
import jakarta.validation.Valid;

import com.campaigniq.dto.CampaignRequest;
import com.campaigniq.dto.CampaignResponse;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.campaigniq.service.CampaignService;
import com.campaigniq.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse createCampaign(
            @Valid @RequestBody CampaignRequest campaignRequest) {

        return campaignService.createCampaign(campaignRequest);
    }

    @GetMapping
    public List<CampaignResponse> getAllCampaigns() {
        return campaignService.getAllCampaigns();
    }
    
    @GetMapping("/search")
    public List<CampaignResponse> searchCampaigns(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CampaignStatus status) {

        return campaignService.searchCampaigns(name, status);
    }
    
    @GetMapping("/{id:[0-9]+}")
    public CampaignResponse getCampaignById(@PathVariable Long id) {
        return campaignService.getCampaignById(id);
    }
    
    @PutMapping("/{id:[0-9]+}")
    public CampaignResponse updateCampaign(
            @PathVariable Long id,
            @Valid @RequestBody CampaignRequest campaignRequest) {

        return campaignService.updateCampaign(id, campaignRequest);
    }
    
    @DeleteMapping("/{id:[0-9]+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCampaign(@PathVariable Long id) {
    	campaignService.deleteCampaign(id);
    }
    
 // FILTER CAMPAIGNS BY STATUS
    @GetMapping("/filter")
    public List<CampaignResponse> filterCampaignsByStatus(
            @RequestParam CampaignStatus status) {

        return campaignService.filterCampaignsByStatus(status);
    }
    		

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
    if (!List.of("id", "campaignName", "budget", "startDate", "endDate", "status")
            .contains(sortBy)) {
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
