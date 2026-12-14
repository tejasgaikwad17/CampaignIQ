
package com.campaigniq.dto;

import java.math.BigDecimal;

public class DashboardResponse {

    private long totalCampaigns;
    private long activeCampaigns;
    private long pausedCampaigns;
    private long completedCampaigns;
    private long cancelledCampaigns;
    private BigDecimal totalBudget;

    public DashboardResponse() {
    }

    public long getTotalCampaigns() {
        return totalCampaigns;
    }

    public void setTotalCampaigns(long totalCampaigns) {
        this.totalCampaigns = totalCampaigns;
    }

    public long getActiveCampaigns() {
        return activeCampaigns;
    }

    public void setActiveCampaigns(long activeCampaigns) {
        this.activeCampaigns = activeCampaigns;
    }

    public long getPausedCampaigns() {
        return pausedCampaigns;
    }

    public void setPausedCampaigns(long pausedCampaigns) {
        this.pausedCampaigns = pausedCampaigns;
    }

    public long getCompletedCampaigns() {
        return completedCampaigns;
    }

    public void setCompletedCampaigns(long completedCampaigns) {
        this.completedCampaigns = completedCampaigns;
    }

    public long getCancelledCampaigns() {
        return cancelledCampaigns;
    }

    public void setCancelledCampaigns(long cancelledCampaigns) {
        this.cancelledCampaigns = cancelledCampaigns;
    }

    public BigDecimal getTotalBudget() {
        return totalBudget;
    }

    public void setTotalBudget(BigDecimal totalBudget) {
        this.totalBudget = totalBudget;
    }
}
