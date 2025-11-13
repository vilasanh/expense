package com.sanh.expense.exception;

import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class ErrorAdvisor {
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(BaseException ex){
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setErrorCode(HttpStatus.EXPECTATION_FAILED.value());
        errorResponse.setTimestamp(LocalDateTime.now());
        return new ResponseEntity<>(errorResponse,HttpStatus.EXPECTATION_FAILED);
    }
    // ✅ เพิ่มเมธอดนี้เพื่อดัก HttpMessageNotReadableException (JSON parse error)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(LocalDateTime.now());
        errorResponse.setErrorCode(HttpStatus.BAD_REQUEST.value());

        if (ex.getMessage() != null && ex.getMessage().contains("com.sanh.expense.models.Role")) {
            errorResponse.setMessage("Invalid role value. Accepted values: USER, ADMIN");
        } else {
            errorResponse.setMessage("Invalid request format or unreadable JSON");
        }

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }


    @Data
    public  static class ErrorResponse{
       private String message;
       private int errorCode;
       private LocalDateTime timestamp;
    }
}
