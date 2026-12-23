package kr.or.ddit.dto;

import org.apache.ibatis.plugin.Signature;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//사용자가 전송한 등록 데이터를 담는 DTO
public class IncidentRequest {
	
	//제목은 필수이며 최대 100자
		@NotBlank(message="제목은 필수입니다.")
		@Size(max=100,message="제목은 100자 이하입니다.")
		private String title;
		
		//내용은 필수이며 최대 1000자
		@NotBlank(message="내용은 필수입니다.")
		@Size(max=1000,message="내용은 1000자 이하입니다.")
		private String content;
	
	public String getTitle() {
		return title;
	}
	
	public void setTitle(String title) {
		this.title= title;
	}
	
	public String getContent() {
		return content;
	}
	
	public void setContent(String content) {
		this.content=content;
	}
	
}
