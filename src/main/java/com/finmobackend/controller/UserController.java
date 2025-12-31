package com.finmobackend.controller;

import com.finmobackend.domain.user.User;
import com.finmobackend.repository.UserRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;
    private final SecurityUtil securityUtil; // 주입 받기

    record UserMeResponse(Long userId, String email, String name) {}

    @GetMapping("/me")
    public ResponseEntity<UserMeResponse> getMyInfo() {

        String email = securityUtil.getLoginUserEmail(); // 인스턴스 메서드 호출

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("사용자 없음"));

        return ResponseEntity.ok(new UserMeResponse(
                user.getUserId(),
                user.getEmail(),
                user.getName()
        ));
    }
}
