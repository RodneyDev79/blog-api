package com.example.blog_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.blog_api.dto.PostRequestDTO;
import com.example.blog_api.dto.PostResponseDTO;
import com.example.blog_api.service.BlogPostService;

@RestController
@RequestMapping("/api/posts")
public class BlogPostController {
	
	private final BlogPostService postService;
	
	public BlogPostController(BlogPostService postService) {
		this.postService = postService;
	}
	
	@GetMapping
	public ResponseEntity<List<PostResponseDTO>> getAllPosts(){
		List<PostResponseDTO> posts = postService.getAllPublicPosts();
		return ResponseEntity.ok(posts);
	}
	
	@GetMapping("/id")
	public ResponseEntity<PostResponseDTO> getPostById(@PathVariable Long id){
		try {
			PostResponseDTO post = postService.getPublicPostById(id);
			return ResponseEntity.ok(post);
		} catch (RuntimeException e) {
			return ResponseEntity.notFound().build();
		}
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<PostResponseDTO> createPost(@RequestBody PostRequestDTO requestDTO){
		PostResponseDTO newPost = postService.createPost(requestDTO);
		return new ResponseEntity<>(newPost, HttpStatus.CREATED);
	}
	
	@PreAuthorize("hasRole('ADMIN')") 
    @PutMapping("/{id}")
	public ResponseEntity<PostResponseDTO> updatePost(@PathVariable Long id, @RequestBody PostRequestDTO requestDTO){
		return ResponseEntity.ok().build();
	}
	
	@PreAuthorize("hasRole('ADMIN')") 
    @DeleteMapping("/{id}") 
	public ResponseEntity<Void> deletePost(@PathVariable Long id){
		return ResponseEntity.noContent().build();
	}
}
