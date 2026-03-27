package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Evaluation;
import java.util.List;

public interface EvaluationService extends IService<Evaluation> {
    List<Evaluation> getByCoachId(Long coachId);
    boolean addEvaluation(Evaluation evaluation);
}
