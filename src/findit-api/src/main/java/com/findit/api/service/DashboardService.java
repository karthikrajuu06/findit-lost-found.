package com.findit.api.service;

import com.findit.api.dto.DashboardStatsResponse;
import com.findit.api.entity.ItemStatus;
import com.findit.api.repository.ClaimRepository;
import com.findit.api.repository.FoundItemRepository;
import com.findit.api.repository.LostItemRepository;
import com.findit.api.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UserRepository userRepo;
    private final LostItemRepository lostRepo;
    private final FoundItemRepository foundRepo;
    private final ClaimRepository claimRepo;

    public DashboardService(UserRepository userRepo, LostItemRepository lostRepo,
                            FoundItemRepository foundRepo, ClaimRepository claimRepo) {
        this.userRepo = userRepo;
        this.lostRepo = lostRepo;
        this.foundRepo = foundRepo;
        this.claimRepo = claimRepo;
    }

    public DashboardStatsResponse getStats() {
        long totalUsers = userRepo.count();
        long totalLost = lostRepo.count();
        long totalFound = foundRepo.count();
        long totalClaims = claimRepo.count();
        long openLost = lostRepo.findByStatusOrderByDateDesc(ItemStatus.OPEN).size();
        long openFound = foundRepo.findByStatusOrderByDateDesc(ItemStatus.OPEN).size();
        long resolvedFound = foundRepo.findByStatusOrderByDateDesc(ItemStatus.RETURNED).size();

        return new DashboardStatsResponse(
                totalUsers,
                totalLost,
                totalFound,
                totalClaims,
                openLost,
                openFound,
                resolvedFound
        );
    }
}
