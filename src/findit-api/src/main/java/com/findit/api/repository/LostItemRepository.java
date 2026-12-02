package com.findit.api.repository;

import com.findit.api.entity.ItemStatus;
import com.findit.api.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LostItemRepository extends JpaRepository<LostItem, Integer>, JpaSpecificationExecutor<LostItem> {

    List<LostItem> findByUserIdOrderByDateDesc(Integer userId);

    List<LostItem> findByStatusOrderByDateDesc(ItemStatus status);
}
