package com.findit.api.dto;

public class DashboardStatsResponse {

    private long totalUsers;
    private long totalLostItems;
    private long totalFoundItems;
    private long totalClaims;
    private long openLostItems;
    private long openFoundItems;
    private long resolvedFoundItems;

    public DashboardStatsResponse() {}

    public DashboardStatsResponse(long totalUsers, long totalLostItems, long totalFoundItems,
                                  long totalClaims, long openLostItems, long openFoundItems,
                                  long resolvedFoundItems) {
        this.totalUsers = totalUsers;
        this.totalLostItems = totalLostItems;
        this.totalFoundItems = totalFoundItems;
        this.totalClaims = totalClaims;
        this.openLostItems = openLostItems;
        this.openFoundItems = openFoundItems;
        this.resolvedFoundItems = resolvedFoundItems;
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalLostItems() { return totalLostItems; }
    public void setTotalLostItems(long totalLostItems) { this.totalLostItems = totalLostItems; }
    public long getTotalFoundItems() { return totalFoundItems; }
    public void setTotalFoundItems(long totalFoundItems) { this.totalFoundItems = totalFoundItems; }
    public long getTotalClaims() { return totalClaims; }
    public void setTotalClaims(long totalClaims) { this.totalClaims = totalClaims; }
    public long getOpenLostItems() { return openLostItems; }
    public void setOpenLostItems(long openLostItems) { this.openLostItems = openLostItems; }
    public long getOpenFoundItems() { return openFoundItems; }
    public void setOpenFoundItems(long openFoundItems) { this.openFoundItems = openFoundItems; }
    public long getResolvedFoundItems() { return resolvedFoundItems; }
    public void setResolvedFoundItems(long resolvedFoundItems) { this.resolvedFoundItems = resolvedFoundItems; }
}
