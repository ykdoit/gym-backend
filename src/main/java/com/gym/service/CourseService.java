package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Course;
import java.util.List;
import java.util.Map;

public interface CourseService extends IService<Course> {
    List<Course> getByCoachId(Long coachId);
    boolean checkConflict(Course course);
    List<Map<String, Object>> getConflictDetails(Course course);
    List<Map<String, Object>> getHotCourses();
}
