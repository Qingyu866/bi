package com.efficiency.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.efficiency.entity.PlanTemplate;
import com.efficiency.mapper.PlanTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final PlanTemplateMapper planTemplateMapper;

    public List<PlanTemplate> getPublicTemplates() {
        LambdaQueryWrapper<PlanTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlanTemplate::getIsPublic, 1)
               .orderByDesc(PlanTemplate::getCreatedAt);
        return planTemplateMapper.selectList(wrapper);
    }

    public List<PlanTemplate> getTemplatesByType(String taskType) {
        LambdaQueryWrapper<PlanTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlanTemplate::getIsPublic, 1)
               .eq(PlanTemplate::getTaskType, taskType)
               .orderByDesc(PlanTemplate::getCreatedAt);
        return planTemplateMapper.selectList(wrapper);
    }

    public PlanTemplate getTemplateById(Long id) {
        return planTemplateMapper.selectById(id);
    }

    public PlanTemplate createTemplate(PlanTemplate template) {
        planTemplateMapper.insert(template);
        return template;
    }

    public void deleteTemplate(Long id) {
        planTemplateMapper.deleteById(id);
    }
}
