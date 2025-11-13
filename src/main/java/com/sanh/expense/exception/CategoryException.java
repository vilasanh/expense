package com.sanh.expense.exception;

public class CategoryException extends RuntimeException {
    public CategoryException(String message) {
        super(message);
    }

    public static CategoryException invalidCategoryType() {
        return new CategoryException("invalid.category.type");
    }

    public static CategoryException categoryTypeNotFound() {
        return new CategoryException("category.type.not.found");
    }
//----------------------------------------------------------------------------

    public static CategoryException categoryNameAlreadyExists() {
        return new CategoryException("category.name.already.exists");
    }

    public static CategoryException categoryNameNotFound() {
        return new CategoryException("category.name.not.found");
    }
    public static CategoryException notFoundCategoryById(){
        return new CategoryException("not.found.category.by.id");
    }
    public static CategoryException notFoundCategoryByName(){
        return new CategoryException("not.found.category.by.name");
    }
}
