package com.example.kimi.rule;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户类型规则 - 判断用户类型、注册时间等
 */
@Component
public class UserTypeRuleStrategy implements RuleStrategy {
    
    @Override
    public String getType() {
        return "USER_TYPE";
    }
    
    @Override
    public RuleResult evaluate(JsonNode config, RuleContext context) {
        String userType = context.getUserType();
        
        // 检查用户类型
        if (config.has("allowedTypes")) {
            JsonNode types = config.get("allowedTypes");
            Set<String> allowedTypes = new HashSet<>();
            for (JsonNode type : types) {
                allowedTypes.add(type.asText());
            }
            
            if (!allowedTypes.contains(userType)) {
                return RuleResult.reject("用户类型不符合要求，当前类型: " + userType);
            }
        }
        
        // 检查新用户（注册时间在N天内）
        if (config.has("newUserDays")) {
            int days = config.get("newUserDays").asInt();
            LocalDateTime registerTime = context.getUserRegisterTime();
            
            if (registerTime == null) {
                return RuleResult.reject("无法获取用户注册时间");
            }
            
            long daysSinceRegister = ChronoUnit.DAYS.between(registerTime, LocalDateTime.now());
            if (daysSinceRegister > days) {
                return RuleResult.reject("仅限注册" + days + "天内的新用户参与");
            }
        }
        
        // 检查老用户（注册时间超过N天）
        if (config.has("oldUserDays")) {
            int days = config.get("oldUserDays").asInt();
            LocalDateTime registerTime = context.getUserRegisterTime();
            
            if (registerTime == null) {
                return RuleResult.reject("无法获取用户注册时间");
            }
            
            long daysSinceRegister = ChronoUnit.DAYS.between(registerTime, LocalDateTime.now());
            if (daysSinceRegister < days) {
                return RuleResult.reject("仅限注册超过" + days + "天的老用户参与");
            }
        }
        
        return RuleResult.pass("用户类型规则通过");
    }
}
