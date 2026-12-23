package kr.or.ddit.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import kr.or.ddit.dto.IncidentRequest;
import kr.or.ddit.service.IncidentService;
import kr.or.ddit.vo.IncidentVO;

//운영문의 관련 HTTP 요청을 처리하는 클래스
	@RestController
	@RequestMapping("/api/incidents")
public class IncidentController {

		private final IncidentService service;
		
		//생성자로 Service 주입
		public IncidentController(IncidentService service) {
			this.service=service;
		}
		
		//기존 서버 상태 확인
		@GetMapping("/health")
		public String health() {
			return "HSI API OK";
		}
		
		//운영문의 전체 목록 조회
		@GetMapping
		public List<IncidentVO> list(){
			return service.list();
		}
		
		// POST/api/incidents
		@PostMapping
		public ResponseEntity<IncidentVO> create(
				@Valid@RequestBody IncidentRequest request){
			
			//Service에 등록 요청 전달
			IncidentVO created=service.create(request);
			
			//HTTP 201 Created 응답
			return ResponseEntity
					.status(HttpStatus.CREATED)
					.body(created);
		}
		
		// GET/api/incidents/1
		@GetMapping("/{id}")
		public IncidentVO detail(@PathVariable Long id) {
			return service.detail(id);
		}
		
		//PUT: 문의 내용 수정
		@PutMapping("/{id}")
		public IncidentVO update(
				@PathVariable Long id,
				@Valid@RequestBody IncidentRequest request) {
			
			return service.update(id, request);
		}
		
		//PATCH: 처리 완료
		@PatchMapping("/{id}/complete")
		public IncidentVO complete(@PathVariable Long id) {
			return service.complete(id);
		}
		
		//DELETE: 문의 취소
		@DeleteMapping("/{id}")
		public ResponseEntity<Void> cancel(@PathVariable Long id){
			
			service.cancel(id);
			return ResponseEntity.noContent().build();
		}
	
}
