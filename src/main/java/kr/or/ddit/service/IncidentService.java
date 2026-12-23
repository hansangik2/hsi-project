package kr.or.ddit.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import kr.or.ddit.dto.IncidentRequest;
import kr.or.ddit.mapper.IncidentMapper;
import kr.or.ddit.vo.IncidentVO;

//운영문의 관련 업무를 처리하는 Service
@Service
public class IncidentService {
	
	private final IncidentMapper mapper;
	
	//생성자를 통해 Mapper 주입
	public IncidentService(IncidentMapper mapper) {
		this.mapper=mapper;
	}
	
	//전체 문의 조회
	public List<IncidentVO> list(){
		return mapper.selectList();
	}
	
	//새로운 운영문의 등록
	public IncidentVO create(IncidentRequest request) {
		
		IncidentVO vo= new IncidentVO();
		
		//요청 DTO의 값을 VO로 옮김
		vo.setTitle(request.getTitle());
		vo.setContent(request.getContent());
		
		//Mapper를 통해 DB에 INSERT
		mapper.insert(vo);
		
		//등록한 데이터 반환(자동 생성 ID 포함)
		vo.setStatus("WAIT");
		return vo;
	}
	
	//문의번호로 상세 조회
	public IncidentVO detail(Long id) {
		
		IncidentVO vo=mapper.selectById(id);
		
		//데이터가 없으면 404 응답
		if(vo==null) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,"문의가 없습니다");
		}
		return vo;
	}
	
	//문의 내용 수정
	public IncidentVO update(Long id,IncidentRequest request) {
		
		detail(id); //문의가 없으면 404
		
		if(request==null ||
				request.getTitle()==null ||
				request.getTitle().isBlank() ||
				request.getContent()==null ||
				request.getContent().isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "제목과 내용을 입력하세요.");
		}
		
		int count=mapper.updateIfWaiting(
				id, request.getTitle(), request.getContent());
		
		if(count!=1) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT, "수정할 수 없는 상태입니다.");
		}
		
		return detail(id); //수정된 데이터 반환
	}
	
		//운영문의 처리 완료
		public IncidentVO complete(Long id) {
			
			detail(id); //존재 여부 확인
			
			int count=mapper.completeIfWaiting(id);
			
			if(count!=1) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT,"이미 처리된 문의입니다.");
			}
			
			return detail(id);
		
	}
		
		//데이터를 남겨두는 논리삭제
		public void cancel(Long id) {
			
			detail(id); //존재 여부 확인
			
			int count= mapper.cancelIfWaiting(id);
			
			if(count!=1) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT,"취소할 수 없는 상태입니다.");
			}
		}

}
