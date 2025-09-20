package com.example.lostfound.web;

import com.example.lostfound.domain.User;
import com.example.lostfound.repository.UserRepository;
import com.example.lostfound.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public record RegisterReq(@NotBlank String username, @NotBlank String password, String studentId, String mobile) {}
    public record LoginReq(@NotBlank String username, @NotBlank String password) {}

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody @Valid RegisterReq req) {
        User u = new User();
        u.setUsername(req.username());
        u.setPasswordEnc(passwordEncoder.encode(req.password()));
        u.setStudentId(req.studentId());
        u.setMobile(req.mobile());
        userRepository.save(u);
        String token = JwtUtil.generateToken(u.getUsername());
        Map<String, Object> m = new HashMap<>();
        m.put("token", token);
        m.put("userId", u.getUserId());
        return m;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody @Valid LoginReq req) {
        User u = userRepository.findByUsername(req.username()).orElseThrow();
        if (!passwordEncoder.matches(req.password(), u.getPasswordEnc())) {
            throw new RuntimeException("用户名或密码错误");
        }
        String token = JwtUtil.generateToken(u.getUsername());
        Map<String, Object> m = new HashMap<>();
        m.put("token", token);
        m.put("userId", u.getUserId());
        return m;
    }
}


