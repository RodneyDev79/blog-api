package com.example.blog_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.blog_api.model.BlogPost;

@Repository
public interface BlogPostRepository extends JpaRepository<BlogPost, Long>{
	
	List<BlogPost> findByPublishedTrueOrderByPublishedDateDesc();
	
	Optional<BlogPost> findByIdAndPublishedTrue(Long id);
}
