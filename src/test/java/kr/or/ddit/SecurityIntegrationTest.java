
package kr.or.ddit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import kr.or.ddit.service.AuthService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    // 테스트 1: JWT가 없으면 접근 차단
    @Test
    void 토큰없으면_401() throws Exception {

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isUnauthorized());
    }

    // 테스트 2: 정상 JWT로 문의 목록 조회
    @Test
    void 정상토큰이면_200() throws Exception {

        // 테스트 계정으로 실제 JWT 발급
        String token = authService.login(
                "testuser", "test-only-password-123");

        // 발급된 JWT로 보호 API 요청
        mockMvc.perform(get("/api/incidents")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
