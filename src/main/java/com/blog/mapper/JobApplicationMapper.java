package com.blog.mapper;

import com.blog.domain.ApplicantDto;
import com.blog.domain.JobApplicationDto;
import com.blog.domain.MyApplicationDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobApplicationMapper {

    int insert(JobApplicationDto dto);

    // 이미 지원했는지 확인
    JobApplicationDto findByJobAndUser(@Param("jobPostId") Long jobPostId, @Param("userId") Long userId);

    // 사용자별 지원 목록 (공고 정보 포함)
    List<MyApplicationDto> findApplicationsByUserId(@Param("userId") Long userId);

    // 공고별 지원자 목록 (채용자용: 이름, 연락처, 지원일시)
    List<ApplicantDto> findApplicantsByJobPostId(@Param("jobPostId") Long jobPostId);

    // 지원 1건 조회
    JobApplicationDto findById(@Param("id") Long id);

    // 지원 1건의 지원자 정보 (applicationId로)
    ApplicantDto findApplicantByApplicationId(@Param("applicationId") Long applicationId);

    // 지원 상태 변경
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    // 같은 공고의 다른 지원 모두 REJECTED로
    int rejectOthersByJobPostId(@Param("jobPostId") Long jobPostId, @Param("excludeApplicationId") Long excludeApplicationId);
}
