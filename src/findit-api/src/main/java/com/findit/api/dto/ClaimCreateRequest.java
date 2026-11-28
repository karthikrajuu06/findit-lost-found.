package com.findit.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ClaimCreateRequest {

    @NotNull(message = "Found item ID is required")
    private Integer foundItemId;

    @NotBlank(message = "Proof details cannot be empty")
    private String proofDetails;

    public ClaimCreateRequest() {}

    public ClaimCreateRequest(Integer foundItemId, String proofDetails) {
        this.foundItemId = foundItemId;
        this.proofDetails = proofDetails;
    }

    public Integer getFoundItemId() { return foundItemId; }
    public void setFoundItemId(Integer foundItemId) { this.foundItemId = foundItemId; }
    public String getProofDetails() { return proofDetails; }
    public void setProofDetails(String proofDetails) { this.proofDetails = proofDetails; }
}
