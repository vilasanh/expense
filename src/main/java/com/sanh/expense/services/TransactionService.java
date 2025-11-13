package com.sanh.expense.services;

import com.sanh.expense.dto.request.TransactionRequest;
import com.sanh.expense.exception.BaseException;
import com.sanh.expense.exception.CategoryException;
import com.sanh.expense.exception.TransactionException;
import com.sanh.expense.exception.UserException;
import com.sanh.expense.models.Category;
import com.sanh.expense.models.CategoryType;
import com.sanh.expense.models.Transaction;
import com.sanh.expense.models.User;
import com.sanh.expense.repositories.CategoryRepository;
import com.sanh.expense.repositories.TransactionRepository;
import com.sanh.expense.repositories.UserRepository;
import com.sanh.expense.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;


    public Transaction createTransaction(TransactionRequest request) throws BaseException {
        System.out.println("User Id: " + JwtUtils.getCurrentId());
        if (JwtUtils.getCurrentId() == null || userRepository.findById(JwtUtils.getCurrentId()).isEmpty()) {
            throw UserException.userNotFound();
        }
        User user = userRepository.findById(JwtUtils.getCurrentId()).orElseThrow(UserException::userNotFound);
        Category category = categoryRepository.findByName(request.getCategory().getName()).orElseThrow(CategoryException::notFoundCategoryByName);

        //Create new Object User for manual set field of user
        User user1 = new User();
        user1.setId(user.getId());
        user1.setUsername(user.getUsername());
        user1.setEmail(user.getEmail());

        //Create new Object Category for manual set field of category
        Category category1 = new Category();
        category1.setId(category.getId());
        category1.setName(category.getName());
        category1.setType(category.getType());


        Transaction transaction = new Transaction();

        transaction.setUser(user1);
        transaction.setCategory(category1);
        transaction.setAmount(request.getAmount());
        transaction.setNote(request.getNote());
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getAllTransactionByUserId(String userId) throws TransactionException {
        if (userId == null || userId.isEmpty() || transactionRepository.findAllTransactionByUserId(userId).isEmpty()) {
            throw TransactionException.notFoundTransactionByUserId();
        }
        return transactionRepository.findAllTransactionByUserId(userId);
    }

    public List<Transaction> getAllTransactionByCategoryName(String categoryName) throws TransactionException {
        if (categoryName == null || categoryName.isEmpty() || transactionRepository.findAllTransactionByCategoryName(categoryName).isEmpty()) {
            throw TransactionException.notFoundTransactionByCategoryName();
        }
        return transactionRepository.findAllTransactionByCategoryName(categoryName);
    }

    public List<Transaction> getAllTransactionByCategoryType(CategoryType categoryType) throws TransactionException {
        if (categoryType == null || transactionRepository.findAllTransactionByCategoryType(categoryType).isEmpty()) {
            throw TransactionException.notFoundTransactionByCategoryType();
        }
        if (categoryType != CategoryType.EXPENSE &&
                categoryType != CategoryType.INCOME &&
                categoryType != CategoryType.TRANSFER) {
            throw TransactionException.invalidTransactionByCategoryType();
        }
        return transactionRepository.findAllTransactionByCategoryType(categoryType);
    }

    public Transaction getTransactionById(String id) throws TransactionException {
        return transactionRepository.findById(id).orElseThrow(TransactionException::notFoundTransactionById);
    }

    public void deleteTransaction(String id) throws TransactionException {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(TransactionException::notFoundTransactionById);
        transactionRepository.delete(transaction);
    }


}
