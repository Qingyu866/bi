package com.efficiency.service.tool;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public abstract class AbstractTool implements Tool {

    @Override
    public String execute(Map<String, String> params) {
        try {
            validateParams(params);
            String result = doExecute(params);
            log.info("工具 {} 执行成功", getName());
            return result;
        } catch (Exception e) {
            log.error("工具 {} 执行失败: {}", getName(), e.getMessage());
            return "工具执行失败: " + e.getMessage();
        }
    }

    protected void validateParams(Map<String, String> params) {
    }

    protected abstract String doExecute(Map<String, String> params);

    protected String getRequiredParam(Map<String, String> params, String key) {
        String value = params.get(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("缺少必需参数: " + key);
        }
        return value;
    }

    protected String getOptionalParam(Map<String, String> params, String key, String defaultValue) {
        String value = params.get(key);
        return value != null && !value.isEmpty() ? value : defaultValue;
    }
}
