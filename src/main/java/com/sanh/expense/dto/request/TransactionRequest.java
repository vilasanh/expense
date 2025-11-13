package com.sanh.expense.dto.request;

import com.sanh.expense.models.Category;
import com.sanh.expense.models.User;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionRequest {
    private User user;

    private Category category;
    private BigDecimal amount;
    private String note;
}
