package kr.or.ddit.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kr.or.ddit.vo.IncidentVO;

//MyBatis에서 SQL을 실행하기 위한 인터페이스
@Mapper
public interface IncidentMapper {
	
	//전체 운영문의 조회
	List<IncidentVO> selectList();
	
	//운영문의 등록: 성공한 INSERT 행의 개수 반환
	int insert(IncidentVO incident);
	
	//문의번호로 한 건 조회
	IncidentVO selectById(@Param("id")Long id);
	
	//대기 중인 문의만 수정
	int updateIfWaiting(
			@Param("id")Long id,
			@Param("title")String title,
			@Param("content")String content);
	
	//대기 중인 문의를 완료 처리
	int completeIfWaiting(@Param("id")Long id);
	
	//대기 중인 문의를 취소 처리
	int cancelIfWaiting(@Param("id")Long id);

}
