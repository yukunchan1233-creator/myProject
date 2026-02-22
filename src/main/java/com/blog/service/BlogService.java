package com.blog.service;

import com.blog.domain.BlogDto;
import com.blog.domain.BlogPostDto;
import com.blog.domain.CommentDto;
import com.blog.domain.CommentPostDto;
import com.blog.mapper.BlogMapper;
import com.blog.mapper.CommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogMapper blogMapper;
    private final CommentMapper commentMapper;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // 게시글 목록
    public List<BlogDto> getList() {
        return blogMapper.findAllWithAuthor().stream()
                .map(this::toBlogDto)
                .collect(Collectors.toList());
    }

    // 게시글 상세
    public BlogDto getDetail(Long id) {
        BlogPostDto p = blogMapper.findByIdWithAuthor(id);
        if (p == null) return null;
        return toBlogDto(p);
    }

    // 게시글 등록
    @Transactional
    public Long write(BlogPostDto dto) {
        blogMapper.insert(dto);
        return dto.getId();
    }

    // 댓글 목록
    public List<CommentDto> getComments(Long blogId) {
        return commentMapper.findByBlogIdWithAuthor(blogId).stream()
                .map(this::toCommentDto)
                .collect(Collectors.toList());
    }

    // 댓글 등록
    @Transactional
    public void addComment(CommentPostDto dto) {
        commentMapper.insert(dto);
    }

    // 전체 댓글 목록 (관리자)
    public List<CommentDto> getCommentsForAdmin() {
        return commentMapper.findAllForAdmin().stream()
                .map(this::toCommentDto)
                .collect(Collectors.toList());
    }

    // 댓글 삭제
    @Transactional
    public void deleteComment(Long id) {
        commentMapper.deleteById(id);
    }

    // 게시글 수
    public int countPosts() {
        return blogMapper.count();
    }

    // 댓글 수
    public int countComments() {
        return commentMapper.count();
    }

    private BlogDto toBlogDto(BlogPostDto p) {
        return BlogDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .content(p.getContent())
                .authorName(p.getAuthorName())
                .createdAtStr(p.getCreatedAt() != null ? p.getCreatedAt().format(FMT) : "")
                .build();
    }

    private CommentDto toCommentDto(CommentPostDto c) {
        return CommentDto.builder()
                .id(c.getId())
                .blogId(c.getBlogId())
                .content(c.getContent())
                .authorName(c.getAuthorName())
                .createdAtStr(c.getCreatedAt() != null ? c.getCreatedAt().format(FMT) : "")
                .blogTitle(c.getBlogTitle())
                .build();
    }
}
