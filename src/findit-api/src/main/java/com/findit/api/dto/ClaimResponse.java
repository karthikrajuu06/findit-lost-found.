package com.findit.api.dto;

import com.findit.api.entity.Claim;
import com.findit.api.entity.ClaimStatus;
import java.time.LocalDateTime;

public class ClaimResponse {

    private Integer id;
    private Integer foundItemId;
    private String foundItemName;
    private String foundItemLocation;
    private Integer claimantId;
    private String claimantName;
    private String claimantPhone;
    private String claimantEmail;
    private Integer finderId;
    private String finderName;
    private String proofDetails;
    private ClaimStatus status;
    private LocalDateTime createdAt;

    public ClaimResponse() {}

    public static ClaimResponse fromEntity(Claim claim) {
        ClaimResponse r = new ClaimResponse();
        r.id = claim.getId();
        if (claim.getFoundItem() != null) {
            r.foundItemId = claim.getFoundItem().getId();
            r.foundItemName = claim.getFoundItem().getName();
            r.foundItemLocation = claim.getFoundItem().getLocation();
            if (claim.getFoundItem().getUser() != null) {
                r.finderId = claim.getFoundItem().getUser().getId();
                r.finderName = claim.getFoundItem().getUser().getName();
            }
        }
        if (claim.getClaimant() != null) {
            r.claimantId = claim.getClaimant().getId();
            r.claimantName = claim.getClaimant().getName();
            r.claimantPhone = claim.getClaimant().getPhone();
            r.claimantEmail = claim.getClaimant().getEmail();
        }
        r.proofDetails = claim.getProofDetails();
        r.status = claim.getStatus();
        r.createdAt = claim.getCreatedAt();
        return r;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getFoundItemId() { return foundItemId; }
    public void setFoundItemId(Integer foundItemId) { this.foundItemId = foundItemId; }
    public String getFoundItemName() { return foundItemName; }
    public void setFoundItemName(String foundItemName) { this.foundItemName = foundItemName; }
    public String getFoundItemLocation() { return foundItemLocation; }
    public void setFoundItemLocation(String foundItemLocation) { this.foundItemLocation = foundItemLocation; }
    public Integer getClaimantId() { return claimantId; }
    public void setClaimantId(Integer claimantId) { this.claimantId = claimantId; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
    public String getClaimantPhone() { return claimantPhone; }
    public void setClaimantPhone(String claimantPhone) { this.claimantPhone = claimantPhone; }
    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }
    public Integer getFinderId() { return finderId; }
    public void setFinderId(Integer finderId) { this.finderId = finderId; }
    public String getFinderName() { return finderName; }
    public void setFinderName(String finderName) { this.finderName = finderName; }
    public String getProofDetails() { return proofDetails; }
    public void setProofDetails(String proofDetails) { this.proofDetails = proofDetails; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
