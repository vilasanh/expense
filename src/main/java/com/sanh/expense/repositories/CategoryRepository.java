package com.sanh.expense.repositories;

import com.sanh.expense.models.Category;
import com.sanh.expense.models.CategoryType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category>findByName(String name);
    Optional<Category> findById(String id);
    List<Category> getAllByType(CategoryType type);
    Optional<Category>findCategoryIdByName(String name);
}
