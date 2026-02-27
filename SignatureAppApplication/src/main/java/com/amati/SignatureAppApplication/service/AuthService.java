package com.amati.SignatureAppApplication.service;

import com.amati.SignatureAppApplication.dto.LoginRequest;
import com.amati.SignatureAppApplication.dto.RegisterRequest;
import com.amati.SignatureAppApplication.model.User;
import com.amati.SignatureAppApplication.repository.UserRepository;
import com.amati.SignatureAppApplication.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;


    //Register New user
    public String register(RegisterRequest req) {
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));

        userRepo.save(user);
        return "User registered successfully";
    }

    //Login user -> JwT token
    public String login(LoginRequest req) {
        User user= userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!encoder.matches(req.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid Password");
        }

        return jwtUtil.generateToken(user.getEmail());
    }
}
