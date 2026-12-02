package com.findit.api.repository;

import com.findit.api.entity.FoundItem;
import com.findit.api.entity.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoundItemRepository extends JpaRepository<FoundItem, Integer>, JpaSpecificationExecutor<FoundItem> {

    List<FoundItem> findByUserIdOrderByDateDesc(Integer userId);

    List<FoundItem> findByStatusOrderByDateDesc(ItemStatus status);
}
