package com.example.blog_api.dto;

import lombok.Data;

@Data
public class PostRequestDTO {
	private String title;
	private String content;
	private boolean published;

}
