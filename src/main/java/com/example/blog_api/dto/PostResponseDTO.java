package com.example.blog_api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostResponseDTO {
	
	private Long id;
	private String title;
	private String content;
	private String authorUsername;
	private LocalDateTime publishedDate;
	private boolean published;
}
