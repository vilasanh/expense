package com.sanh.expense.exception;

import com.sanh.expense.models.Transaction;

public class TransactionException extends  BaseException{
    public TransactionException(String message){
        super(message);
    }
    public static TransactionException  notFoundTransactionByCategoryName(){
        return new TransactionException("not.found.transaction.by.category.name");
    }
    public static TransactionException  notFoundTransactionByCategoryType(){
        return new TransactionException("not.found.transaction.by.category.type");
    }

    public static TransactionException notFoundTransactionByUserId(){
        return new TransactionException("not.found.transaction.by.user.id");
    }
    public static TransactionException invalidTransactionByCategoryType(){
        return new TransactionException("invalid.transaction.by.category.type");
    }
    public static TransactionException notFoundTransactionById(){
        return new TransactionException("not.found.transaction.by.id");
    }




}
