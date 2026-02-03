package com.example.kimi.rule;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间规则 - 判断是否在允许的时间段内
 */
@Component
public class TimeRuleStrategy implements RuleStrategy {
    
    @Override
    public String getType() {
        return "TIME";
    }
    
    @Override
    public RuleResult evaluate(JsonNode config, RuleContext context) {
        LocalDateTime now = context.getCurrentTime();
        
        // 检查允许的时间段
        if (config.has("startTime") && config.has("endTime")) {
            String startStr = config.get("startTime").asText();
            String endStr = config.get("endTime").asText();
            
            LocalTime start = LocalTime.parse(startStr, DateTimeFormatter.ofPattern("HH:mm"));
            LocalTime end = LocalTime.parse(endStr, DateTimeFormatter.ofPattern("HH:mm"));
            LocalTime current = now.toLocalTime();
            
            if (current.isBefore(start) || current.isAfter(end)) {
                return RuleResult.reject("不在活动时间段内，允许时间: " + startStr + " - " + endStr);
            }
        }
        
        // 检查星期几
        if (config.has("weekdays")) {
            int currentDay = now.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
            JsonNode weekdays = config.get("weekdays");
            boolean allowed = false;
            
            for (JsonNode day : weekdays) {
                if (day.asInt() == currentDay) {
                    allowed = true;
                    break;
                }
            }
            
            if (!allowed) {
                return RuleResult.reject("今日不允许参与活动");
            }
        }
        
        return RuleResult.pass("时间规则通过");
    }
}
