package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Evaluation;
import com.gym.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private com.gym.service.MemberCourseService memberCourseService;

    /**
     * 提交评价 - 会员和教练可访问
     * 会员评价课程，教练录入教学评价
     */
    @PostMapping
    @RequireRole({3, 1, 2})
    public Result<Void> submit(@RequestBody Evaluation evaluation) {
        // 会员提交时：强制设置memberId为当前用户，并验证是否预约过该课程
        if (UserContext.isMember()) {
            evaluation.setMemberId(UserContext.getCurrentUserId());
            if (evaluation.getCourseId() != null) {
                long bookingCount = memberCourseService.count(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.MemberCourse>()
                        .eq(com.gym.entity.MemberCourse::getMemberId, UserContext.getCurrentUserId())
                        .eq(com.gym.entity.MemberCourse::getCourseId, evaluation.getCourseId())
                        .ne(com.gym.entity.MemberCourse::getStatus, 3)
                );
                if (bookingCount == 0) {
                    return Result.error(400, "您未预约该课程，无法评价");
                }
            }
        }
        // 教练提交时：强制设置coachId为当前用户
        if (UserContext.isCoach()) {
            evaluation.setCoachId(UserContext.getCurrentUserId());
        }

        boolean success = evaluationService.addEvaluation(evaluation);
        if (!success) {
            return Result.error(400, "评价提交失败，请检查课程/教练信息");
        }
        return Result.success(null, "评价提交成功");
    }

    /**
     * 获取教练的评价列表 - 管理员和教练可访问
     */
    @GetMapping("/coach/{coachId}")
    @RequireRole({3, 2})
    public Result<PageResult<Evaluation>> getByCoach(
            @PathVariable Long coachId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 教练只能查看自己的评价
        if (UserContext.isCoach() && !coachId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权查看他人评价");
        }

        Page<Evaluation> pageResult = evaluationService.page(
            new Page<>(page, size),
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getCoachId, coachId)
                .orderByDesc(Evaluation::getCreateTime)
        );
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }
}