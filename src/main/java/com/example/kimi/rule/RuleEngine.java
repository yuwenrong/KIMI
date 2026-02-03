package com.example.kimi.rule;

import com.example.kimi.entity.Rule;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 规则引擎 - 管理和执行规则
 */
@Component
public class RuleEngine {
    
    private final Map<String, RuleStrategy> strategies = new HashMap<>();
    private final ObjectMapper objectMapper;
    
    public RuleEngine(List<RuleStrategy> strategyList, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // 注册所有规则策略
        for (RuleStrategy strategy : strategyList) {
            strategies.put(strategy.getType(), strategy);
        }
    }
    
    /**
     * 执行单条规则
     */
    public RuleResult executeRule(Rule rule, RuleContext context) {
        if (!rule.getEnabled()) {
            return RuleResult.pass("规则已禁用");
        }
        
        RuleStrategy strategy = strategies.get(rule.getType());
        if (strategy == null) {
            return RuleResult.reject("未知的规则类型: " + rule.getType());
        }
        
        try {
            JsonNode config = objectMapper.readTree(rule.getConfig());
            return strategy.evaluate(config, context);
        } catch (Exception e) {
            return RuleResult.reject("规则解析错误: " + e.getMessage());
        }
    }
    
    /**
     * 执行多条规则（默认全部通过才算通过）
     */
    public RuleResult executeRules(List<Rule> rules, RuleContext context) {
        return executeRules(rules, context, MatchMode.ALL);
    }
    
    /**
     * 执行多条规则
     * 
     * @param rules 规则列表
     * @param context 规则上下文
     * @param mode 匹配模式: ALL-全部通过, ANY-任一通过
     */
    public RuleResult executeRules(List<Rule> rules, RuleContext context, MatchMode mode) {
        if (rules == null || rules.isEmpty()) {
            return RuleResult.pass("无规则限制");
        }
        
        // 按优先级排序
        List<Rule> sortedRules = new ArrayList<>(rules);
        sortedRules.sort(Comparator.comparing(Rule::getPriority));
        
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<String> messages = new ArrayList<>();
        Map<String, Object> rewardContext = new HashMap<>();
        
        int passedCount = 0;
        
        for (Rule rule : sortedRules) {
            RuleResult result = executeRule(rule, context);
            
            if (result.isPassed()) {
                passedCount++;
                
                // 累计优惠金额
                if (result.getDiscountAmount() != null) {
                    totalDiscount = totalDiscount.add(result.getDiscountAmount());
                }
                
                // 合并上下文
                rewardContext.putAll(result.getContext());
                
                if (result.getMessage() != null) {
                    messages.add(result.getMessage());
                }
                
                // ANY模式下，第一个通过就返回
                if (mode == MatchMode.ANY) {
                    return RuleResult.pass("满足任一规则")
                            .withDiscount(totalDiscount)
                            .withContext("details", rewardContext);
                }
            } else {
                // ALL模式下，任一失败就返回失败
                if (mode == MatchMode.ALL) {
                    return RuleResult.reject(result.getMessage());
                }
            }
        }
        
        // 根据模式返回结果
        if (mode == MatchMode.ALL && passedCount == rules.size()) {
            return RuleResult.pass(String.join(", ", messages))
                    .withDiscount(totalDiscount)
                    .withContext("details", rewardContext);
        } else if (mode == MatchMode.ANY && passedCount > 0) {
            return RuleResult.pass("满足部分规则")
                    .withDiscount(totalDiscount)
                    .withContext("details", rewardContext);
        } else {
            return RuleResult.reject("未满足任何规则条件");
        }
    }
    
    /**
     * 匹配模式
     */
    public enum MatchMode {
        ALL,  // 全部规则通过
        ANY   // 任一规则通过
    }
}
