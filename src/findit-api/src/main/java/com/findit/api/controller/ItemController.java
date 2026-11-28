package com.findit.api.controller;

import com.findit.api.dto.ItemCreateRequest;
import com.findit.api.dto.ItemResponse;
import com.findit.api.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // ---------- Lost Items ----------

    @PostMapping("/lost")
    public ResponseEntity<ItemResponse> reportLost(@RequestParam Integer userId,
                                                   @Valid @RequestBody ItemCreateRequest req) {
        return new ResponseEntity<>(itemService.reportLost(userId, req), HttpStatus.CREATED);
    }

    @GetMapping("/lost")
    public ResponseEntity<List<ItemResponse>> searchLost(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(itemService.searchLost(keyword, category, location));
    }

    @GetMapping("/lost/{id}")
    public ResponseEntity<ItemResponse> getLostById(@PathVariable Integer id) {
        return ResponseEntity.ok(itemService.getLostById(id));
    }

    @GetMapping("/lost/user/{userId}")
    public ResponseEntity<List<ItemResponse>> getMyLost(@PathVariable Integer userId) {
        return ResponseEntity.ok(itemService.getMyLost(userId));
    }

    @DeleteMapping("/lost/{id}")
    public ResponseEntity<Void> deleteLost(@PathVariable Integer id, @RequestParam Integer userId) {
        itemService.deleteLost(userId, id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Found Items ----------

    @PostMapping("/found")
    public ResponseEntity<ItemResponse> reportFound(@RequestParam Integer userId,
                                                    @Valid @RequestBody ItemCreateRequest req) {
        return new ResponseEntity<>(itemService.reportFound(userId, req), HttpStatus.CREATED);
    }

    @GetMapping("/found")
    public ResponseEntity<List<ItemResponse>> searchFound(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(itemService.searchFound(keyword, category, location));
    }

    @GetMapping("/found/{id}")
    public ResponseEntity<ItemResponse> getFoundById(@PathVariable Integer id) {
        return ResponseEntity.ok(itemService.getFoundById(id));
    }

    @GetMapping("/found/user/{userId}")
    public ResponseEntity<List<ItemResponse>> getMyFound(@PathVariable Integer userId) {
        return ResponseEntity.ok(itemService.getMyFound(userId));
    }

    @DeleteMapping("/found/{id}")
    public ResponseEntity<Void> deleteFound(@PathVariable Integer id, @RequestParam Integer userId) {
        itemService.deleteFound(userId, id);
        return ResponseEntity.noContent().build();
    }
}
