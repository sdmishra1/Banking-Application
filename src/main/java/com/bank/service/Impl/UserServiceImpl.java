package com.bank.service.Impl;

import com.bank.config.JwtUtil;
import com.bank.dto.RegisterRequest;
import com.bank.entity.User;
import com.bank.repository.UserRepository;
import com.bank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private  final JwtUtil jwtUtil;

    @Override
    public User register(RegisterRequest request) {
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new RuntimeException(("email already existes!"));
        }

        User user  = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();

        return userRepository.save(user);
    }

    @Override
    public String login(String email, String password) {
        User user  = userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("User not found"));
        if(!passwordEncoder.matches(password , user.getPassword())){
            throw new RuntimeException("invalid password!");
        }
        return jwtUtil.generateToken(user.getEmail(),user.getRole());
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(()->new RuntimeException("user not found with id:"+id));
    }
}
