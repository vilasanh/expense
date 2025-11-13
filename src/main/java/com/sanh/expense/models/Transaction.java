package com.sanh.expense.models;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "transactions")
@Data
public class Transaction {
    @Id
    private String id;

    private User user;// change toUser user
    private Category category;

    private BigDecimal amount; // "+" is income and "-" is expense
    private  String note; // details  example : "Buy a book"

    private LocalDateTime createdAt;




}
