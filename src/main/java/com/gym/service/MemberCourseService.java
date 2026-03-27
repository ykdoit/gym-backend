package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.MemberCourse;
import java.util.List;
import java.util.Map;

public interface MemberCourseService extends IService<MemberCourse> {
    List<MemberCourse> getByMemberId(Long memberId);
    List<MemberCourse> getByCourseId(Long courseId);
    boolean enroll(Long memberId, Long courseId);
    boolean cancel(Long recordId);
    boolean checkInCourse(Long recordId);
    Long getMonthRevenue();
    List<Map<String, Object>> getRevenueTrend();
    List<Map<String, Object>> getHotCourses();
}
