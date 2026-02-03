package com.example.kimi.rule;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * 渠道规则 - 判断参与渠道是否符合要求
 */
@Component
public class ChannelRuleStrategy implements RuleStrategy {
    
    @Override
    public String getType() {
        return "CHANNEL";
    }
    
    @Override
    public RuleResult evaluate(JsonNode config, RuleContext context) {
        String channel = context.getChannel();
        
        if (channel == null) {
            return RuleResult.reject("未指定参与渠道");
        }
        
        // 检查允许的渠道
        if (config.has("allowedChannels")) {
            JsonNode channels = config.get("allowedChannels");
            Set<String> allowedChannels = new HashSet<>();
            for (JsonNode ch : channels) {
                allowedChannels.add(ch.asText());
            }
            
            if (!allowedChannels.contains(channel)) {
                return RuleResult.reject("当前渠道不允许参与活动，允许渠道: " + allowedChannels);
            }
        }
        
        // 检查禁止的渠道
        if (config.has("forbiddenChannels")) {
            JsonNode channels = config.get("forbiddenChannels");
            for (JsonNode ch : channels) {
                if (ch.asText().equals(channel)) {
                    return RuleResult.reject("当前渠道被禁止参与活动");
                }
            }
        }
        
        return RuleResult.pass("渠道规则通过");
    }
}
