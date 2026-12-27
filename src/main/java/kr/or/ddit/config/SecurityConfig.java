package kr.or.ddit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		// 서버에 로그인 세션을 저장하지 않음
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		// JWT 기반 REST API 준비(현재는 로컬 테스트용)
		http.csrf(AbstractHttpConfigurer::disable);

		// API 접근 권한 설정
		http.authorizeHttpRequests(auth -> auth
				// 서버 상태 확인은 누구나 가능
				.requestMatchers("/api/incidents/health").permitAll()
				
				// 로그인 요청은 인증 없이 허용
				.requestMatchers("/api/auth/login").permitAll()

				// 나머지는 인증된 사용자만 접근
				.anyRequest().authenticated());

		// JWT Bearer 토큰 인증 사용
		http.oauth2ResourceServer(oauth2 ->
		    oauth2.jwt(Customizer.withDefaults())
		);

		// 기본 로그인 페이지 비활성화
		http.formLogin(AbstractHttpConfigurer::disable);

		return http.build();
	}

}
