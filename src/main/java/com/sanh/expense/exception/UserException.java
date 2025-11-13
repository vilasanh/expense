package com.sanh.expense.exception;

public class UserException extends BaseException{
    public UserException(String message){
        super(message);
    }

    public static UserException userNotFound(){
        return new UserException("user.not.found");
    }
    public static UserException userAlreadyExists(){
        return new UserException("user.already.exists");
    }
    public static UserException userNotAuthorized(){
        return new UserException("user.not.authorized");
    }
    public static UserException userRoleNotValid(){
        return new UserException("user.role.not.valid");
    }
}
