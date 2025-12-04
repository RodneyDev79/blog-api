package com.example.blog_api.dto;

import lombok.Data;

@Data
public class RegisterDTO {
	private String username;
	private String email;
	private String password;
}
