# 운영 문의 관리 프로젝트 (hsi-project)

Spring Boot와 MyBatis를 사용해 운영 문의를 관리하는 REST API를 구현했습니다. 문의 등록부터 조회, 수정, 처리 완료, 취소까지 연결하고 인증 및 자동 테스트를 추가했습니다.

## 사용 기술

- Java 21 / Spring Boot 4.1.4
- Spring MVC, Spring Security, JWT(HS256)
- MyBatis, H2 Database
- Maven, JUnit, MockMvc
- Docker, GitHub Actions

## 주요 기능

- 운영 문의 등록, 목록·상세 조회, 제목·내용 수정
- 문의 상태 관리: `WAIT` → `DONE` 또는 `CANCELLED`
- 문의 취소 시 데이터를 지우지 않고 상태를 변경하는 논리 삭제
- `WAIT` 상태에서만 수정·완료·취소할 수 있도록 조건 검사
- 입력값 검증 및 상황별 HTTP 오류 응답 (`400`, `404`, `409`)

## API 구성

| 메서드 | 경로 | 기능 |
|---|---|---|
| `GET` | `/api/incidents/health` | 서버 상태 확인 (인증 불필요) |
| `POST` | `/api/auth/login` | 실습용 계정 로그인 및 JWT 발급 (인증 불필요) |
| `POST` | `/api/incidents` | 문의 등록 |
| `GET` | `/api/incidents` | 문의 목록 조회 |
| `GET` | `/api/incidents/{id}` | 문의 상세 조회 |
| `PUT` | `/api/incidents/{id}` | 제목·내용 수정 |
| `PATCH` | `/api/incidents/{id}/complete` | 처리 완료 |
| `DELETE` | `/api/incidents/{id}` | 문의 취소 (논리 삭제) |

## 구현하면서 신경 쓴 부분

Controller는 HTTP 요청과 응답을 처리하고, Service는 문의 상태와 변경 가능 여부를 검사하며, Mapper는 MyBatis XML의 SQL을 실행하도록 역할을 나눴습니다.

문의 상태에 따라 수정과 취소 가능 여부를 구분했습니다. `WAIT` 상태에서는 수정·완료·취소가 가능하지만, 이미 완료되거나 취소된 문의는 다시 변경할 수 없도록 했습니다. 변경 SQL에도 `STATUS = 'WAIT'` 조건을 두었습니다.

## Spring Security와 JWT

- `POST /api/auth/login`에서 실습용 계정을 검증하고 30분 유효한 HS256 JWT를 발급합니다.
- 로그인과 헬스체크는 공개하고, 문의 API는 Bearer 토큰 인증을 요구합니다.
- 서버에 로그인 세션을 저장하지 않는 `STATELESS` 방식입니다.
- 실습용 로그인 계정과 JWT 서명키는 소스에 넣지 않고 환경 변수에서 읽습니다.

현재는 환경 변수로 설정한 실습용 단일 계정을 사용합니다. DB 기반 사용자 관리나 운영 서비스 수준의 인증 기능을 구현한 것은 아닙니다.

로컬 실행 시 필요한 환경 변수: `JWT_SECRET`(Base64로 인코딩한 32바이트 이상 키), `AUTH_USERNAME`, `AUTH_PASSWORD`.

## 테스트

- HTTP 요청을 직접 보내 CRUD 기능과 `400`, `404`, `409` 오류 응답을 확인했습니다.
- 로그인으로 JWT를 발급하고, 토큰 없이 문의 API 호출 시 `401`, 정상 토큰으로 호출 시 `200`을 확인했습니다.
- JUnit 전체 **6개 통과** (`Failures: 0`, `Errors: 0`)
  - `IncidentServiceTest`: 등록·조회, 처리 완료, 완료된 문의 취소 차단 — 3개
  - `SecurityIntegrationTest`: 토큰 없이 접근 차단, 정상 JWT로 접근 허용 — 2개
  - `HsiProjectApplicationTests`: 애플리케이션 컨텍스트 실행 — 1개
- 테스트 환경은 `test` 프로필과 별도 H2 인메모리 DB 설정을 사용합니다.

## 빌드 및 자동 실행

- Maven: `mvn clean test`로 테스트를 실행합니다.
- GitHub Actions: `main` 브랜치 push 및 pull request 시 Java 21 환경에서 `mvn -B clean test`를 실행하도록 구성했습니다. **2026년 12월 27일 Java CI 실행 성공**을 확인했습니다.
- Docker: 멀티 스테이지 Dockerfile로 이미지 빌드 및 컨테이너 실행을 확인했습니다. (Docker 실행 확인은 JWT 추가 이전 버전 기준입니다.)

[GitHub Actions 실행 내역](https://github.com/hansangik2/hsi-project/actions)

## 프로젝트 범위

학습 및 포트폴리오를 위한 개인 프로젝트입니다. 데이터베이스는 H2 인메모리 방식이라 애플리케이션을 재시작하면 저장 데이터가 초기화됩니다.
