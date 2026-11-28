package com.findit.api.service;

import com.findit.api.dto.ClaimCreateRequest;
import com.findit.api.dto.ClaimResponse;
import com.findit.api.entity.Claim;
import com.findit.api.entity.ClaimStatus;
import com.findit.api.entity.FoundItem;
import com.findit.api.entity.ItemStatus;
import com.findit.api.entity.Role;
import com.findit.api.entity.User;
import com.findit.api.exception.BadRequestException;
import com.findit.api.exception.ResourceNotFoundException;
import com.findit.api.repository.ClaimRepository;
import com.findit.api.repository.FoundItemRepository;
import com.findit.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaimService {

    private final ClaimRepository claimRepo;
    private final FoundItemRepository foundRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    public ClaimService(ClaimRepository claimRepo, FoundItemRepository foundRepo,
                        UserRepository userRepo, NotificationService notificationService) {
        this.claimRepo = claimRepo;
        this.foundRepo = foundRepo;
        this.userRepo = userRepo;
        this.notificationService = notificationService;
    }

    @Transactional
    public ClaimResponse submitClaim(Integer claimantId, ClaimCreateRequest req) {
        User claimant = userRepo.findById(claimantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + claimantId));
        FoundItem foundItem = foundRepo.findById(req.getFoundItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Found item not found: " + req.getFoundItemId()));

        if (foundItem.getStatus() != ItemStatus.OPEN) {
            throw new BadRequestException("This item is no longer available for claims (Status: " + foundItem.getStatus() + ").");
        }
        if (foundItem.getUser().getId().equals(claimantId)) {
            throw new BadRequestException("You cannot claim an item that you reported finding.");
        }
        if (claimRepo.existsByFoundItemIdAndClaimantIdAndStatus(foundItem.getId(), claimantId, ClaimStatus.PENDING)) {
            throw new BadRequestException("You already have an active pending claim on this item.");
        }

        Claim claim = new Claim(foundItem, claimant, req.getProofDetails().trim());
        Claim saved = claimRepo.save(claim);

        // Notify finder
        notificationService.notifyUser(foundItem.getUser().getId(),
                "New claim #" + saved.getId() + " submitted on your found item '" + foundItem.getName() +
                "' by " + claimant.getName() + ". Review proof in Claims.");

        return ClaimResponse.fromEntity(saved);
    }

    public List<ClaimResponse> getMyClaims(Integer claimantId) {
        return claimRepo.findByClaimantIdOrderByCreatedAtDesc(claimantId).stream()
                .map(ClaimResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ClaimResponse> getClaimsForMyItems(Integer finderId) {
        return claimRepo.findByFoundItemUserIdOrderByCreatedAtDesc(finderId).stream()
                .map(ClaimResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ClaimResponse> getAllClaims() {
        return claimRepo.findAll().stream()
                .map(ClaimResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public ClaimResponse approveClaim(Integer reviewerId, Integer claimId) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimId));
        User reviewer = userRepo.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + reviewerId));

        FoundItem item = claim.getFoundItem();
        boolean isFinder = item.getUser().getId().equals(reviewerId);
        boolean isAdmin = reviewer.getRole() == Role.ADMIN;

        if (!isFinder && !isAdmin) {
            throw new BadRequestException("You do not have permission to review this claim.");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BadRequestException("Claim is already " + claim.getStatus());
        }

        // Approve current claim
        claim.setStatus(ClaimStatus.APPROVED);
        claimRepo.save(claim);

        // Mark item as RETURNED
        item.setStatus(ItemStatus.RETURNED);
        foundRepo.save(item);

        // Reject competing pending claims
        List<Claim> competing = claimRepo.findByFoundItemIdOrderByCreatedAtDesc(item.getId());
        for (Claim c : competing) {
            if (!c.getId().equals(claim.getId()) && c.getStatus() == ClaimStatus.PENDING) {
                c.setStatus(ClaimStatus.REJECTED);
                claimRepo.save(c);
                notificationService.notifyUser(c.getClaimant().getId(),
                        "Your claim #" + c.getId() + " on '" + item.getName() + "' was closed as the item was returned to another verified claimant.");
            }
        }

        // Notify winner
        String finderContact = item.getUser().getName() + " (Phone: " + item.getUser().getPhone() + ")";
        notificationService.notifyUser(claim.getClaimant().getId(),
                "Congratulations! Your claim #" + claim.getId() + " on '" + item.getName() + "' was APPROVED. Contact finder: " + finderContact);

        return ClaimResponse.fromEntity(claim);
    }

    @Transactional
    public ClaimResponse rejectClaim(Integer reviewerId, Integer claimId) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimId));
        User reviewer = userRepo.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + reviewerId));

        FoundItem item = claim.getFoundItem();
        boolean isFinder = item.getUser().getId().equals(reviewerId);
        boolean isAdmin = reviewer.getRole() == Role.ADMIN;

        if (!isFinder && !isAdmin) {
            throw new BadRequestException("You do not have permission to review this claim.");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BadRequestException("Claim is already " + claim.getStatus());
        }

        claim.setStatus(ClaimStatus.REJECTED);
        Claim updated = claimRepo.save(claim);

        notificationService.notifyUser(claim.getClaimant().getId(),
                "Your claim #" + claim.getId() + " for '" + item.getName() + "' was rejected. The proof provided did not match.");

        return ClaimResponse.fromEntity(updated);
    }
}
