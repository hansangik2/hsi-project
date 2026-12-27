package kr.or.ddit.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import kr.or.ddit.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    // 생성자로 Service 연결
    public AuthController(AuthService service) {
        this.service = service;
    }

    // 로그인 요청 데이터
    public record LoginRequest(String username, String password) {}

    // POST /api/auth/login
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        // 계정 검증 후 JWT 발급
        String token = service.login(
                request.username(), request.password());

        return Map.of(
                "accessToken", token,
                "tokenType", "Bearer"
        );
    }
}