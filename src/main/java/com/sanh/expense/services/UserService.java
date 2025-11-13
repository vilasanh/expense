package com.sanh.expense.services;

import com.sanh.expense.dto.request.LoginRequest;
import com.sanh.expense.dto.request.SignupRequest;
import com.sanh.expense.dto.response.JwtResponse;
import com.sanh.expense.exception.UserException;
import com.sanh.expense.models.Role;
import com.sanh.expense.models.User;
import com.sanh.expense.repositories.UserRepository;
import com.sanh.expense.utils.JwtUtils;
import com.sanh.expense.utils.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public ResponseEntity<?> userLogin(LoginRequest request) throws UserException {
        try {
            // 1️⃣ ตรวจสอบ username และ password ผ่าน AuthenticationManager
            //    ถ้าข้อมูลถูกต้อง จะ return Authentication object ที่มีข้อมูลของ user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),  // username ที่ผู้ใช้ส่งมา
                            request.getPassword()   // password ที่ผู้ใช้ส่งมา
                    )
            );

            // 2️⃣ เก็บข้อมูลการยืนยันตัวตนของ user ไว้ใน SecurityContext (session ปัจจุบัน)
            //    เพื่อให้ Spring Security รู้ว่าผู้ใช้คนนี้ "ล็อกอินอยู่"
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 3️⃣ สร้าง JWT token จากข้อมูลการยืนยันตัวตน (authentication)
            //    เพื่อใช้ส่งกลับไปยัง client และใช้ในการเรียก API อื่นๆ โดยไม่ต้องล็อกอินใหม่
            String jwt = jwtUtils.generateToken(authentication);

            // 4️⃣ ดึงข้อมูลรายละเอียดของผู้ใช้จาก Authentication (principal)
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            // 5️⃣ ดึง role ทั้งหมดของ user จาก authorities และแปลงเป็น Enum Role
            List<Role> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority) // ดึงชื่อ role เช่น "USER" หรือ "ADMIN"
                    .map(Role::valueOf)                  // แปลง String → Enum Role
                    .toList();

            // 6️⃣ สร้าง response object ที่บรรจุ JWT + ข้อมูล user และส่งกลับไปให้ client
            return ResponseEntity.ok(new JwtResponse(
                    jwt,                     // token
                    userDetails.getId(),     // user id
                    userDetails.getUsername(), // username
                    userDetails.getEmail(),  // email
                    roles                    // list ของ roles
            ));

        } catch (Exception e) {
            // 7️⃣ ถ้าเกิด error ระหว่างล็อกอิน เช่น username/password ไม่ถูกต้อง
            //    ตรวจสอบว่าเป็น UserException หรือไม่ ถ้าใช่ก็โยนกลับไป
            if (e instanceof UserException) throw (UserException) e;

            // ถ้าไม่ใช่ (เช่น BadCredentialsException) ให้โยนเป็น "User not found"
            throw UserException.userNotFound();
        }
    }

    public ResponseEntity<?> userRegister(SignupRequest request) throws UserException {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("User already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());


        // Validate roles: must explicitly be USER or ADMIN
        if (request.getRole() == null || request.getRole().isEmpty()) {
            throw UserException.userRoleNotValid();
        }
        if (request.getRole().contains(Role.USER) && !request.getRole().contains(Role.ADMIN)) {
            user.setRoles(List.of(Role.USER));
        } else if (request.getRole().contains(Role.ADMIN) && !request.getRole().contains(Role.USER)) {
            user.setRoles(List.of(Role.ADMIN));
        } else {
            // Either contains both roles or unknown/invalid combination
            throw UserException.userRoleNotValid();
        }

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }

    public ResponseEntity<?> userLogout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("User logged out successfully");
    }

    public User getUserById(String id) throws UserException {
        return userRepository.findById(id).orElseThrow(UserException::userNotFound);
    }

    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    public ResponseEntity<?> updateUser(String id, User user) throws UserException {
        User existUser = userRepository.findById(id).orElseThrow(UserException::userNotFound);
        existUser.setUsername(user.getUsername());
        existUser.setEmail(user.getEmail());
        existUser.setUpdatedAt(LocalDateTime.now());
        userRepository.save(existUser);
        return ResponseEntity.ok("User updated successfully");
    }

    public ResponseEntity<?> deleteUser(String id) throws UserException {
        User user = userRepository.findById(id).orElseThrow(UserException::userNotFound);
        userRepository.delete(user);
        return ResponseEntity.ok("User deleted successfully");
    }

}



