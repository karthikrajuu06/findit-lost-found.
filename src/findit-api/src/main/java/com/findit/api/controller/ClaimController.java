package com.findit.api.controller;

import com.findit.api.dto.ClaimCreateRequest;
import com.findit.api.dto.ClaimResponse;
import com.findit.api.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "*")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(@RequestParam Integer claimantId,
                                                     @Valid @RequestBody ClaimCreateRequest req) {
        return new ResponseEntity<>(claimService.submitClaim(claimantId, req), HttpStatus.CREATED);
    }

    @GetMapping("/user/{claimantId}")
    public ResponseEntity<List<ClaimResponse>> getMyClaims(@PathVariable Integer claimantId) {
        return ResponseEntity.ok(claimService.getMyClaims(claimantId));
    }

    @GetMapping("/for-my-items/{finderId}")
    public ResponseEntity<List<ClaimResponse>> getClaimsForMyItems(@PathVariable Integer finderId) {
        return ResponseEntity.ok(claimService.getClaimsForMyItems(finderId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ClaimResponse> approveClaim(@PathVariable Integer id,
                                                      @RequestParam Integer reviewerId) {
        return ResponseEntity.ok(claimService.approveClaim(reviewerId, id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ClaimResponse> rejectClaim(@PathVariable Integer id,
                                                     @RequestParam Integer reviewerId) {
        return ResponseEntity.ok(claimService.rejectClaim(reviewerId, id));
    }
}
