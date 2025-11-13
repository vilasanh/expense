package com.sanh.expense.services;

import com.sanh.expense.exception.CategoryException;
import com.sanh.expense.models.Category;
import com.sanh.expense.models.CategoryType;
import com.sanh.expense.repositories.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public Category createCategory(Category category)throws CategoryException{
        Optional<Category> existCategory=categoryRepository.findByName(category.getName());
        if(existCategory.isPresent()){
            throw CategoryException.categoryNameAlreadyExists();
        }
        Category category1= new Category();
        category1.setName(category.getName());
        
        if(category.getType().equals(CategoryType.INCOME)){
            category1.setType(CategoryType.INCOME);
        }else if(category.getType().equals(CategoryType.EXPENSE)){
            category1.setType(CategoryType.EXPENSE);
        }else if(category.getType().equals(CategoryType.TRANSFER)){
            category1.setType(CategoryType.TRANSFER);
        }else{
            throw CategoryException.invalidCategoryType();
        }
        
        category1.setCreatedAt(LocalDateTime.now());
        category1.setUpdatedAt(LocalDateTime.now());

        return categoryRepository.save(category1);
    }

    public Category updateCategory(String id, Category category) throws CategoryException{
        Category existCategory=categoryRepository.findById(id).orElseThrow(CategoryException::categoryTypeNotFound);
        existCategory.setName(category.getName());

        if(category.getType().equals(CategoryType.INCOME)){
            existCategory.setType(CategoryType.INCOME);
        }else if(category.getType().equals(CategoryType.EXPENSE)){
            existCategory.setType(CategoryType.EXPENSE);
        }else if(category.getType().equals(CategoryType.TRANSFER)){
            existCategory.setType(CategoryType.TRANSFER);
        }else{
            throw CategoryException.invalidCategoryType();
        }

        existCategory.setUpdatedAt(LocalDateTime.now());
        return categoryRepository.save(existCategory);
    }
    public void deleteCategory(String id)throws CategoryException{
        categoryRepository.findById(id).orElseThrow(CategoryException::categoryTypeNotFound);
        categoryRepository.deleteById(id);
    }
    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public List<Category> getAllCategoriesByType(CategoryType categoryType)throws CategoryException { //OK
        if(categoryType==null){
            throw CategoryException.invalidCategoryType();
        }
        if(categoryType !=CategoryType.EXPENSE &&
        categoryType != CategoryType.INCOME &&
        categoryType != CategoryType.TRANSFER){
            throw CategoryException.invalidCategoryType();
        }
        return  categoryRepository.getAllByType(categoryType);
    }
    public Category getCategoryByName(String name)throws CategoryException{
        Optional<Category> category=categoryRepository.findByName(name);
        if(category.isEmpty()){
            throw CategoryException.categoryTypeNotFound();
        }
        return category.get();
    }
}
