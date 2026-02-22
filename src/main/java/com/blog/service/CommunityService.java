package com.blog.service;

import com.blog.domain.CommunityCommentDto;
import com.blog.domain.CommunityPostDto;
import com.blog.mapper.CommunityCommentMapper;
import com.blog.mapper.CommunityPostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

// 커뮤니티 게시글/댓글 서비스 (DB 연동)
@Service
@RequiredArgsConstructor
public class CommunityService {

    private final CommunityPostMapper communityPostMapper;
    private final CommunityCommentMapper communityCommentMapper;

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // 익명 표시명 생성 (디시 스타일)
    private static String toAnonymousAuthor(Long id) {
        return "작성자" + (id != null ? (id % 100000) : 0);
    }

    public List<CommunityPostDto> getPostList(String communityType) {
        List<CommunityPostDto> list = communityPostMapper.findByCommunityType(communityType);
        return list.stream().map(this::toDisplayDto).collect(Collectors.toList());
    }

    @Transactional
    public CommunityPostDto getPostDetail(Long id, String communityType) {
        CommunityPostDto post = communityPostMapper.findByIdAndType(id, communityType);
        if (post == null) return null;
        communityPostMapper.incrementViewCount(id);
        post.setViewCount(post.getViewCount() != null ? post.getViewCount() + 1 : 1);
        return toDisplayDto(post);
    }

    public List<CommunityCommentDto> getComments(Long postId) {
        List<CommunityCommentDto> list = communityCommentMapper.findByPostId(postId);
        return list.stream().map(this::toDisplayCommentDto).collect(Collectors.toList());
    }

    @Transactional
    public Long writePost(String communityType, String title, String content, Long userId) {
        CommunityPostDto dto = CommunityPostDto.builder()
                .userId(userId)
                .communityType(communityType)
                .title(title)
                .content(content)
                .viewCount(0)
                .build();
        communityPostMapper.insert(dto);
        return dto.getId();
    }

    @Transactional
    public void addComment(Long postId, String content, Long userId) {
        CommunityCommentDto dto = CommunityCommentDto.builder()
                .postId(postId)
                .userId(userId)
                .content(content)
                .build();
        communityCommentMapper.insert(dto);
    }

    private CommunityPostDto toDisplayDto(CommunityPostDto p) {
        return CommunityPostDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .content(p.getContent())
                .anonymousAuthor(toAnonymousAuthor(p.getId()))
                .createdAtStr(p.getCreatedAt() != null ? p.getCreatedAt().format(DATE_TIME_FMT) : "")
                .communityType(p.getCommunityType())
                .viewCount(p.getViewCount() != null ? p.getViewCount() : 0)
                .build();
    }

    private CommunityCommentDto toDisplayCommentDto(CommunityCommentDto c) {
        return CommunityCommentDto.builder()
                .id(c.getId())
                .postId(c.getPostId())
                .content(c.getContent())
                .anonymousAuthor(toAnonymousAuthor(c.getId()))
                .createdAtStr(c.getCreatedAt() != null ? c.getCreatedAt().format(DATE_TIME_FMT) : "")
                .build();
    }
}
