package com.example.kimi.rule;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 规则策略接口 - 所有具体规则都实现此接口
 */
public interface RuleStrategy {
    
    /**
     * 获取规则类型
     */
    String getType();
    
    /**
     * 执行规则判断
     * 
     * @param config 规则配置(JSON格式)
     * @param context 规则上下文
     * @return 规则执行结果
     */
    RuleResult evaluate(JsonNode config, RuleContext context);
}
