package com.efficiency.service.tool;

import java.util.Map;

public interface Tool {

    String getName();

    String getDescription();

    String getParameterDescription();

    String execute(Map<String, String> params);
}
