package com.sanh.expense.controllers;

import com.sanh.expense.dto.request.LoginRequest;
import com.sanh.expense.dto.request.SignupRequest;
import com.sanh.expense.exception.BaseException;
import com.sanh.expense.models.User;
import com.sanh.expense.services.UserService;
import com.sanh.expense.utils.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@Valid @RequestBody LoginRequest request) throws BaseException {
        return userService.userLogin(request);
    }

    @PostMapping("/register")
    public ResponseEntity<?> userRegister(@Valid @RequestBody SignupRequest request) throws BaseException {
        return userService.userRegister(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> userLogout() {
        return userService.userLogout();
    }

    @GetMapping("/all")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable String id) throws BaseException {
        return userService.getUserById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody User user) throws BaseException {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) throws BaseException {
        return userService.deleteUser(id);
    }

    @GetMapping("currentId")
    public ResponseEntity<?> getCurrentId() {
        if (JwtUtils.getCurrentId() == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        return ResponseEntity.ok(JwtUtils.getCurrentId());

    }

    @GetMapping("/test/me")
    public ResponseEntity<?>testCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null){
            return ResponseEntity.badRequest().body("User not found");
        }
        return ResponseEntity.ok(Map.of(
                "principal",authentication.getPrincipal(),
                "isAuthorities",authentication.isAuthenticated(),
                "class",authentication.getPrincipal().getClass().getName()
        ));
    }

}



