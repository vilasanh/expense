package com.sanh.expense.dto.response;

import com.sanh.expense.models.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse   {
    private String token;
    private String type="Bearer";
    private String id;
    private String username;
    private String email;
    private List<Role> roles;

    public JwtResponse(String token, String id, String username, String email, List<Role> roles) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }
}
