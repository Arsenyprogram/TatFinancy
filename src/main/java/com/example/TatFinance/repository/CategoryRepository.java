package com.example.TatFinance.repository;

import com.example.TatFinance.entity.Category;
import com.example.TatFinance.enums.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByUserId(Long userId);

    List<Category> findAllByUserIdAndType(Long userId, CategoryType type);

    Set<Category> findAllByIdInAndUserId(Set<Long> ids, Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userId);

    void deleteByUserId(Long userId);


}
