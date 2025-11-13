package com.sanh.expense.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "categories")
@Data
public class    Category {
    @Id
    private String id;
    private String name; // example: salary, bonus, etc.
    private CategoryType type; // income, expense
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
