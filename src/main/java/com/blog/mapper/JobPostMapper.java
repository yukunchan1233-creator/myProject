package com.blog.mapper;

import com.blog.domain.JobPostDto;
import com.blog.domain.JobTaskDto;
import com.blog.domain.MyJobPostDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobPostMapper {

    // 공고 등록
    int insert(JobPostDto jobPost);

    // 업무 목록 등록
    int insertTask(JobTaskDto task);

    // 공고 상세 (채용자 정보 포함)
    JobPostDto findByIdWithEmployer(@Param("id") Long id);

    // 공고 목록 (검색: 지역, 근무일, 요일). workDaysList: 희망 요일 목록(예: ["월"] 또는 ["월","화"]), 각 요일 모두 포함하는 공고만
    List<JobPostDto> findByCondition(@Param("region") String region,
                                     @Param("workStartDate") String workStartDate,
                                     @Param("workEndDate") String workEndDate,
                                     @Param("workDaysList") List<String> workDaysList);

    // 공고 수 (대시보드)
    int count();

    // 채용자별 내 공고 목록 (지원자 수 포함)
    List<MyJobPostDto> findByUserIdWithApplicantCount(@Param("userId") Long userId);

    // 공고 소유자 확인용 (노출기간 무관)
    JobPostDto findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
