
package kr.or.ddit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.context.ActiveProfiles;

import kr.or.ddit.dto.IncidentRequest;
import kr.or.ddit.vo.IncidentVO;

// Spring Boot와 실제 DB를 사용하는 통합 테스트
@SpringBootTest
@ActiveProfiles("test") // JUnit 실행 시 테스트 전용 설정 사용
@Transactional
public class IncidentServiceTest {

    // 테스트할 Service 주입
    @Autowired
    IncidentService service;

    // 테스트에서 공통으로 사용할 문의 데이터 생성
    private IncidentRequest request(String title, String content) {

        IncidentRequest dto = new IncidentRequest();

        dto.setTitle(title);
        dto.setContent(content);

        return dto;
    }

    // 1. 문의 등록 후 정상적으로 조회되는지 확인
    @Test
    void createAndRead() {

        // 테스트용 문의 등록
        IncidentVO created = service.create(request("문의1", "내용1"));

        // 등록된 문의를 ID로 조회
        IncidentVO found = service.detail(created.getId());

        // 제목이 정상적으로 저장됐는지 확인
        assertEquals("문의1", found.getTitle());

        // 새 문의의 초기 상태가 WAIT인지 확인
        assertEquals("WAIT", found.getStatus());
    }

    // 2. WAIT 상태의 문의를 DONE으로 변경
    @Test
    void completeIncident() {

        // 테스트용 문의 등록
        IncidentVO created = service.create(request("문의2", "내용2"));

        // 문의를 완료 상태로 변경
        IncidentVO done = service.complete(created.getId());

        // 완료 처리 결과가 DONE인지 확인
        assertEquals("DONE", done.getStatus());

        // DB에서 다시 조회하여 상태 변경 여부 확인
        IncidentVO found = service.detail(created.getId());

        // 실제 조회 결과도 DONE인지 확인
        assertEquals("DONE", found.getStatus());
    }

    // 3. 완료된 문의의 취소를 차단하는지 확인
    @Test
    void cannotCancelCompletedIncident() {

        // 테스트용 문의 등록
        IncidentVO created = service.create(request("문의3", "내용3"));

        // 문의를 DONE 상태로 변경
        service.complete(created.getId());

        // 완료된 문의를 취소하면 예외가 발생해야 함
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.cancel(created.getId())
        );

        // 예외 상태 코드가 409 CONFLICT인지 확인
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
