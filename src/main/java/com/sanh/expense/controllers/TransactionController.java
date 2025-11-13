package com.sanh.expense.controllers;

import com.sanh.expense.dto.request.TransactionRequest;
import com.sanh.expense.exception.BaseException;
import com.sanh.expense.models.Category;
import com.sanh.expense.models.CategoryType;
import com.sanh.expense.models.Transaction;
import com.sanh.expense.models.User;
import com.sanh.expense.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody TransactionRequest request) throws BaseException {
        transactionService.createTransaction(request);
        return ResponseEntity.ok("Transaction was created");
    }



    @GetMapping("/{userId}")
    public ResponseEntity<List<Transaction>> getTransactionByUserid(@PathVariable String userId)throws BaseException{
        return ResponseEntity.ok(transactionService.getAllTransactionByUserId(userId));

    }
    @GetMapping("{categoryName}")
    public ResponseEntity<List<Transaction>> getTransactionByCategoryName(@PathVariable String categoryName)throws BaseException{
        return ResponseEntity.ok(transactionService.getAllTransactionByCategoryName(categoryName));
    }
    @GetMapping("/all")
    public ResponseEntity<List<Transaction>> getAllTransactions()throws BaseException{
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/categoryType")
    public ResponseEntity<List<Transaction>> getTransactionByCategoryType(@PathVariable CategoryType type)throws BaseException{
        return ResponseEntity.ok(transactionService.getAllTransactionByCategoryType(type));
    }
}
