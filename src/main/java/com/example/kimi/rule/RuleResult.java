package com.example.kimi.rule;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 规则执行结果
 */
public class RuleResult {
    
    private final boolean passed;
    private final String message;
    private final Map<String, Object> context = new HashMap<>();
    
    // 优惠金额
    private BigDecimal discountAmount;
    
    // 奖励内容
    private Object reward;
    
    private RuleResult(boolean passed, String message) {
        this.passed = passed;
        this.message = message;
    }
    
    public static RuleResult pass() {
        return new RuleResult(true, null);
    }
    
    public static RuleResult pass(String message) {
        return new RuleResult(true, message);
    }
    
    public static RuleResult reject(String message) {
        return new RuleResult(false, message);
    }
    
    public RuleResult withDiscount(BigDecimal discount) {
        this.discountAmount = discount;
        return this;
    }
    
    public RuleResult withReward(Object reward) {
        this.reward = reward;
        return this;
    }
    
    public RuleResult withContext(String key, Object value) {
        this.context.put(key, value);
        return this;
    }
    
    // Getters
    public boolean isPassed() {
        return passed;
    }
    
    public String getMessage() {
        return message;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public Object getReward() {
        return reward;
    }
    
    public Map<String, Object> getContext() {
        return context;
    }
}
