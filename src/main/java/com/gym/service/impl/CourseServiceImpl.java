package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Course;
import com.gym.entity.MemberCourse;
import com.gym.mapper.CourseMapper;
import com.gym.service.CourseService;
import com.gym.service.MemberCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Autowired
    @Lazy
    private MemberCourseService memberCourseService;

    @Override
    public List<Course> getByCoachId(Long coachId) {
        return list(new LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, coachId)
                .orderByAsc(Course::getDate));
    }

    @Override
    public boolean checkConflict(Course course) {
        return !getConflictDetails(course).isEmpty();
    }

    @Override
    public List<Map<String, Object>> getConflictDetails(Course course) {
        List<Map<String, Object>> conflicts = new ArrayList<>();

        // 检查教练时间冲突
        List<Course> coachCourses = list(new LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, course.getCoachId())
                .eq(Course::getDate, course.getDate())
                .ne(course.getId() != null, Course::getId, course.getId()));

        for (Course c : coachCourses) {
            if (isTimeOverlap(course.getTime(), c.getTime())) {
                Map<String, Object> conflict = new HashMap<>();
                conflict.put("type", "coach_time");
                conflict.put("message", "教练在此时间段已有课程: " + c.getName() + " (" + c.getTime() + ")");
                conflict.put("conflictCourse", c.getName());
                conflict.put("conflictTime", c.getTime());
                conflicts.add(conflict);
            }
        }

        // 检查场地时间冲突
        if (course.getPlace() != null && !course.getPlace().isEmpty()) {
            List<Course> placeCourses = list(new LambdaQueryWrapper<Course>()
                    .eq(Course::getPlace, course.getPlace())
                    .eq(Course::getDate, course.getDate())
                    .ne(course.getId() != null, Course::getId, course.getId()));

            for (Course c : placeCourses) {
                if (isTimeOverlap(course.getTime(), c.getTime())) {
                    Map<String, Object> conflict = new HashMap<>();
                    conflict.put("type", "place_time");
                    conflict.put("message", "场地在此时间段已被占用: " + c.getName() + " (" + c.getTime() + ")");
                    conflict.put("conflictCourse", c.getName());
                    conflict.put("conflictTime", c.getTime());
                    conflicts.add(conflict);
                }
            }
        }

        return conflicts;
    }

    private boolean isTimeOverlap(String time1, String time2) {
        try {
            String[] parts1 = time1.split("-");
            String[] parts2 = time2.split("-");
            int start1 = convertToMinutes(parts1[0].trim());
            int end1 = convertToMinutes(parts1[1].trim());
            int start2 = convertToMinutes(parts2[0].trim());
            int end2 = convertToMinutes(parts2[1].trim());
            return !(end1 <= start2 || start1 >= end2);
        } catch (Exception e) {
            return false;
        }
    }

    private int convertToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    @Override
    public List<Map<String, Object>> getHotCourses() {
        // 统计每个课程的预约人数（从 member_course 表统计）
        List<MemberCourse> allBookings = memberCourseService.list();

        return allBookings.stream()
                .filter(booking -> booking.getStatus() != 3) // 排除已取消的
                .collect(Collectors.groupingBy(MemberCourse::getCourseName, Collectors.counting()))
                .entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(3)
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", e.getKey());
                    map.put("count", e.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
