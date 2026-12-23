package kr.or.ddit.vo;

//DB의 INCIDENT 테이블 데이터를 담는 객체
public class IncidentVO {
	
	private Long id; //문의 번호(PK)
	private String title; //문의 제목
	private String content; //문의 내용
	private String status; //처리 상태
	
	//문의 번호 조회
	public long getId() {
		return id;
	}
	
	//문의 번호 설정
	public void setId(Long id) {
		this.id=id;
	}
	
	//제목 조회
	public String getTitle() {
		return title;
	}
	
	//제목 설정
	public void setTitle(String title) {
		this.title=title;
	}
	
	//내용 조회
	public String getContent() {
		return content;
	}
	
	//내용 설정
	public void setContent(String content) {
		this.content=content;
	}
	
	//상태 조회
	public String getStatus() {
		return status;
	}
	
	//상태 설정
	public void setStatus(String status) {
		this.status=status;
	}

}
