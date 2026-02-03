package com.example.kimi.rule;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额规则 - 判断订单金额是否满足条件，计算优惠金额
 */
@Component
public class AmountRuleStrategy implements RuleStrategy {
    
    @Override
    public String getType() {
        return "AMOUNT";
    }
    
    @Override
    public RuleResult evaluate(JsonNode config, RuleContext context) {
        BigDecimal orderAmount = context.getOrderAmount();
        
        if (orderAmount == null) {
            return RuleResult.reject("订单金额不能为空");
        }
        
        // 检查最低金额要求
        if (config.has("minAmount")) {
            BigDecimal minAmount = new BigDecimal(config.get("minAmount").asText());
            if (orderAmount.compareTo(minAmount) < 0) {
                return RuleResult.reject("订单金额未达到最低要求: " + minAmount + "元");
            }
        }
        
        // 检查最高金额限制
        if (config.has("maxAmount")) {
            BigDecimal maxAmount = new BigDecimal(config.get("maxAmount").asText());
            if (orderAmount.compareTo(maxAmount) > 0) {
                return RuleResult.reject("订单金额超过最高限制: " + maxAmount + "元");
            }
        }
        
        RuleResult result = RuleResult.pass("金额规则通过");
        
        // 计算满减优惠
        if (config.has("fullReduction")) {
            JsonNode frConfig = config.get("fullReduction");
            BigDecimal threshold = new BigDecimal(frConfig.get("threshold").asText());
            BigDecimal reduction = new BigDecimal(frConfig.get("reduction").asText());
            
            if (orderAmount.compareTo(threshold) >= 0) {
                result = result.withDiscount(reduction);
                result = result.withContext("fullReduction", 
                    "满" + threshold + "减" + reduction);
            }
        }
        
        // 计算折扣优惠
        if (config.has("discount")) {
            BigDecimal discount = new BigDecimal(config.get("discount").asText());
            BigDecimal discountAmount = orderAmount
                .multiply(BigDecimal.ONE.subtract(discount.divide(new BigDecimal("10"), 2, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);
            
            // 如果有满减，取更大的优惠
            BigDecimal currentDiscount = result.getDiscountAmount();
            if (currentDiscount == null || discountAmount.compareTo(currentDiscount) > 0) {
                result = result.withDiscount(discountAmount);
                result = result.withContext("discount", discount + "折");
            }
        }
        
        return result;
    }
}
