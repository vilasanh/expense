package com.sanh.expense.repositories;

import com.sanh.expense.models.CategoryType;
import com.sanh.expense.models.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction>findAllTransactionByCategoryName(String categoryName);
    List<Transaction>findAllTransactionByCategoryType(CategoryType categoryType);
    List<Transaction>findAllTransactionByUserId(String userId);
}
