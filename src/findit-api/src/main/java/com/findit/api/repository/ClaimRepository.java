package com.findit.api.repository;

import com.findit.api.entity.Claim;
import com.findit.api.entity.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Integer> {

    List<Claim> findByFoundItemIdOrderByCreatedAtDesc(Integer foundItemId);

    List<Claim> findByClaimantIdOrderByCreatedAtDesc(Integer claimantId);

    List<Claim> findByFoundItemUserIdOrderByCreatedAtDesc(Integer finderUserId);

    boolean existsByFoundItemIdAndClaimantIdAndStatus(Integer foundItemId, Integer claimantId, ClaimStatus status);
}
