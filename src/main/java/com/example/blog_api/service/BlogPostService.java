package com.example.blog_api.service;

import com.example.blog_api.dto.PostRequestDTO;
import com.example.blog_api.dto.PostResponseDTO;
import com.example.blog_api.model.BlogPost;
import com.example.blog_api.model.User;
import com.example.blog_api.repository.BlogPostRepository;
import com.example.blog_api.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BlogPostService {
	
	private final BlogPostRepository postRepository;
	private final UserRepository userRepository;
	
	public BlogPostService(BlogPostRepository postRepository, UserRepository userRepository) {
		this.postRepository = postRepository;
		this.userRepository = userRepository;
	}
	
	private PostResponseDTO mapToDTO(BlogPost post) {
		
		PostResponseDTO dto = new PostResponseDTO();
		
		dto.setId(post.getId());
		dto.setTitle(post.getTitle());
		dto.setContent(post.getContent());
		dto.setPublished(post.isPublished());
		dto.setPublishedDate(post.getPublishedDate());
		
		if (post.getAuthor() != null) {
			dto.setAuthorUsername(post.getAuthor().getUsername());
		}
		return dto;
	}
	
	public PostResponseDTO createPost(PostRequestDTO requestDto) {
		
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = authentication.getName();
		
		User author = userRepository.findByUsername(username)
				.orElseThrow(() -> new RuntimeException("Author not found: " + username));
		BlogPost post = new BlogPost();
		post.setTitle(requestDto.getTitle());
		post.setContent(requestDto.getContent());
		post.setPublished(requestDto.isPublished());
		post.setAuthor(author);
		
		BlogPost savedPost = postRepository.save(post);
		return mapToDTO(savedPost);
	}
	
	public List<PostResponseDTO> getAllPublicPosts(){
		return postRepository.findByPublishedTrueOrderByPublishedDateDesc().stream()
				.map(this::mapToDTO)
				.collect(Collectors.toList());
	}
	
	public PostResponseDTO getPublicPostById(Long id) {
		BlogPost post = postRepository.findByIdAndPublishedTrue(id)
				.orElseThrow(() -> new RuntimeException("Post not found or not published"));
		return mapToDTO(post);
	}

}
