
package kr.or.ddit.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final JwtEncoder jwtEncoder;
    private final String username;
    private final String passwordHash;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // 생성자 주입: JWT 발급기와 환경 변수 연결
    public AuthService(
            JwtEncoder jwtEncoder,
            @Value("${app.auth.username}") String username,
            @Value("${app.auth.password}") String password) {

        this.jwtEncoder = jwtEncoder;
        this.username = username;

        // 로그인 비밀번호를 BCrypt 해시로 변환해 보관
        this.passwordHash = passwordEncoder.encode(password);
    }

    // 로그인 검증 후 JWT 반환
    public String login(String inputId, String inputPw) {

        // 1. 아이디와 비밀번호 검증
        if (!username.equals(inputId)
                || !passwordEncoder.matches(inputPw, passwordHash)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호 오류");
        }

        // 2. 현재 시각 설정
        Instant now = Instant.now();

        // 3. JWT에 들어갈 정보 구성
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .build();

        // 4. JWT 서명 알고리즘 지정
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // 5. JWT 발급 후 문자열 반환
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
