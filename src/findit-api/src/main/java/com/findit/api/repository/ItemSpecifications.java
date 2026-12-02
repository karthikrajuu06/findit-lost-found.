package com.findit.api.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * PostgreSQL-safe JPA Criteria specifications that avoid untyped NULL parameters in LOWER()/CONCAT().
 */
public final class ItemSpecifications {

    private ItemSpecifications() {
    }

    public static <T> Specification<T> filter(String keyword, String category, String location) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern)
                ));
            }

            if (category != null && !category.trim().isEmpty()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("category").get("name")),
                        category.trim().toLowerCase()
                ));
            }

            if (location != null && !location.trim().isEmpty()) {
                String locPattern = "%" + location.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), locPattern));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
