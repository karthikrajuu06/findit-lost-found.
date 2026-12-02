package com.findit.api.service;

import com.findit.api.dto.ItemCreateRequest;
import com.findit.api.dto.ItemResponse;
import com.findit.api.entity.Category;
import com.findit.api.entity.FoundItem;
import com.findit.api.entity.ItemStatus;
import com.findit.api.entity.LostItem;
import com.findit.api.entity.Role;
import com.findit.api.entity.User;
import com.findit.api.exception.BadRequestException;
import com.findit.api.exception.ResourceNotFoundException;
import com.findit.api.repository.CategoryRepository;
import com.findit.api.repository.FoundItemRepository;
import com.findit.api.repository.ItemSpecifications;
import com.findit.api.repository.LostItemRepository;
import com.findit.api.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final LostItemRepository lostRepo;
    private final FoundItemRepository foundRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    public ItemService(LostItemRepository lostRepo, FoundItemRepository foundRepo,
                       CategoryRepository categoryRepo, UserRepository userRepo,
                       NotificationService notificationService) {
        this.lostRepo = lostRepo;
        this.foundRepo = foundRepo;
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
        this.notificationService = notificationService;
    }

    private Category getOrCreateCategory(String categoryName) {
        String clean = categoryName == null || categoryName.trim().isEmpty() ? "OTHER" : categoryName.trim().toUpperCase();
        return categoryRepo.findByNameIgnoreCase(clean)
                .orElseGet(() -> categoryRepo.save(new Category(clean)));
    }

    // ---------- Lost Items ----------

    @Transactional
    public ItemResponse reportLost(Integer userId, ItemCreateRequest req) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Category category = getOrCreateCategory(req.getCategory());

        LostItem lostItem = new LostItem(
                req.getName().trim(),
                req.getDescription(),
                req.getLocation().trim(),
                req.getDate(),
                req.getImagePath(),
                ItemStatus.OPEN,
                user,
                category
        );
        LostItem saved = lostRepo.save(lostItem);

        // Smart match: Check if someone already found a similar item in the same category
        List<FoundItem> matches = foundRepo.findAll(
                ItemSpecifications.filter(saved.getName(), category.getName(), null),
                Sort.by(Sort.Direction.DESC, "date"));
        for (FoundItem f : matches) {
            if (f.getStatus() == ItemStatus.OPEN && !f.getUser().getId().equals(user.getId())) {
                notificationService.notifyUser(user.getId(),
                        "Potential match found! A '" + f.getName() + "' was reported at '" + f.getLocation() + "'. Check Found items!");
                break;
            }
        }

        return ItemResponse.fromLostItem(saved);
    }

    public List<ItemResponse> searchLost(String keyword, String category, String location) {
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String cat = (category != null && !category.trim().isEmpty()) ? category.trim() : null;
        String loc = (location != null && !location.trim().isEmpty()) ? location.trim() : null;

        return lostRepo.findAll(
                        ItemSpecifications.filter(kw, cat, loc),
                        Sort.by(Sort.Direction.DESC, "date"))
                .stream()
                .map(ItemResponse::fromLostItem)
                .collect(Collectors.toList());
    }

    public List<ItemResponse> getMyLost(Integer userId) {
        return lostRepo.findByUserIdOrderByDateDesc(userId).stream()
                .map(ItemResponse::fromLostItem)
                .collect(Collectors.toList());
    }

    public ItemResponse getLostById(Integer id) {
        LostItem item = lostRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lost item not found: " + id));
        return ItemResponse.fromLostItem(item);
    }

    @Transactional
    public void deleteLost(Integer userId, Integer id) {
        LostItem item = lostRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lost item not found: " + id));
        User user = userRepo.findById(userId).orElseThrow();
        if (!item.getUser().getId().equals(userId) && user.getRole() != Role.ADMIN) {
            throw new BadRequestException("You are not authorized to delete this report.");
        }
        lostRepo.delete(item);
    }

    // ---------- Found Items ----------

    @Transactional
    public ItemResponse reportFound(Integer userId, ItemCreateRequest req) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Category category = getOrCreateCategory(req.getCategory());

        FoundItem foundItem = new FoundItem(
                req.getName().trim(),
                req.getDescription(),
                req.getLocation().trim(),
                req.getDate(),
                req.getImagePath(),
                ItemStatus.OPEN,
                user,
                category
        );
        FoundItem saved = foundRepo.save(foundItem);

        // Smart match: notify owners who reported losing a matching item
        List<LostItem> matches = lostRepo.findAll(
                ItemSpecifications.filter(saved.getName(), category.getName(), null),
                Sort.by(Sort.Direction.DESC, "date"));
        for (LostItem l : matches) {
            if (l.getStatus() == ItemStatus.OPEN && !l.getUser().getId().equals(user.getId())) {
                notificationService.notifyUser(l.getUser().getId(),
                        "Potential match! An item matching '" + l.getName() + "' was found at '" + saved.getLocation() + "'. View Found Items to submit a claim.");
            }
        }

        return ItemResponse.fromFoundItem(saved);
    }

    public List<ItemResponse> searchFound(String keyword, String category, String location) {
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String cat = (category != null && !category.trim().isEmpty()) ? category.trim() : null;
        String loc = (location != null && !location.trim().isEmpty()) ? location.trim() : null;

        return foundRepo.findAll(
                        ItemSpecifications.filter(kw, cat, loc),
                        Sort.by(Sort.Direction.DESC, "date"))
                .stream()
                .map(ItemResponse::fromFoundItem)
                .collect(Collectors.toList());
    }

    public List<ItemResponse> getMyFound(Integer userId) {
        return foundRepo.findByUserIdOrderByDateDesc(userId).stream()
                .map(ItemResponse::fromFoundItem)
                .collect(Collectors.toList());
    }

    public ItemResponse getFoundById(Integer id) {
        FoundItem item = foundRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Found item not found: " + id));
        return ItemResponse.fromFoundItem(item);
    }

    @Transactional
    public void deleteFound(Integer userId, Integer id) {
        FoundItem item = foundRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Found item not found: " + id));
        User user = userRepo.findById(userId).orElseThrow();
        if (!item.getUser().getId().equals(userId) && user.getRole() != Role.ADMIN) {
            throw new BadRequestException("You are not authorized to delete this report.");
        }
        foundRepo.delete(item);
    }
}
