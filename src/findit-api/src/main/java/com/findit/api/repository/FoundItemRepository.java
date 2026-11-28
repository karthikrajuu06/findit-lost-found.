package com.findit.api.repository;

import com.findit.api.entity.FoundItem;
import com.findit.api.entity.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoundItemRepository extends JpaRepository<FoundItem, Integer> {

    List<FoundItem> findByUserIdOrderByDateDesc(Integer userId);

    List<FoundItem> findByStatusOrderByDateDesc(ItemStatus status);

    @Query("SELECT f FROM FoundItem f WHERE " +
           "(:keyword IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR LOWER(f.category.name) = LOWER(:category)) AND " +
           "(:location IS NULL OR LOWER(f.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "ORDER BY f.date DESC")
    List<FoundItem> searchFoundItems(@Param("keyword") String keyword,
                                     @Param("category") String category,
                                     @Param("location") String location);
}
