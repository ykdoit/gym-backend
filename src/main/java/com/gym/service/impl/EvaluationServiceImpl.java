package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Course;
import com.gym.entity.Evaluation;
import com.gym.entity.MemberCourse;
import com.gym.entity.User;
import com.gym.mapper.EvaluationMapper;
import com.gym.service.CourseService;
import com.gym.service.EvaluationService;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private MemberCourseService memberCourseService;

    @Override
    public List<Evaluation> getByCoachId(Long coachId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getCoachId, coachId)
                .orderByDesc(Evaluation::getDate));
    }

    @Override
    public boolean addEvaluation(Evaluation evaluation) {
        Course course = courseService.getById(evaluation.getCourseId());
        User member = userService.getById(evaluation.getMemberId());
        User coach = userService.getById(evaluation.getCoachId());

        if (course == null || member == null || coach == null) {
            return false;
        }

        evaluation.setCourseName(course.getName());
        evaluation.setMemberName(member.getRealName());
        evaluation.setCoachName(coach.getRealName());
        evaluation.setDate(LocalDate.now());

        return save(evaluation);
    }
}
