package com.sanh.expense.dto.request;

import com.sanh.expense.models.Role;
import lombok.Data;

import java.util.List;

@Data
public class SignupRequest {
    private String username;
    private String email;
    private String password;
    private List<Role> role;
}
