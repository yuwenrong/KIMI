package com.example.kimi.service;

import com.example.kimi.dto.ParticipationRequest;
import com.example.kimi.entity.Campaign;
import com.example.kimi.entity.Participation;
import com.example.kimi.entity.User;
import com.example.kimi.repository.ParticipationRepository;
import com.example.kimi.rule.RuleContext;
import com.example.kimi.rule.RuleEngine;
import com.example.kimi.rule.RuleResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class ParticipationService {
    
    private final ParticipationRepository participationRepository;
    private final CampaignService campaignService;
    private final UserService userService;
    private final RuleEngine ruleEngine;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String PARTICIPATION_COUNT_KEY = "participation_count:";
    private static final String STOCK_KEY = "campaign_stock:";
    
    public ParticipationService(ParticipationRepository participationRepository,
                               CampaignService campaignService,
                               UserService userService,
                               RuleEngine ruleEngine,
                               RedisTemplate<String, Object> redisTemplate,
                               ObjectMapper objectMapper) {
        this.participationRepository = participationRepository;
        this.campaignService = campaignService;
        this.userService = userService;
        this.ruleEngine = ruleEngine;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 参与活动
     */
    @Transactional
    public Map<String, Object> participate(ParticipationRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 获取活动和用户
        Campaign campaign = campaignService.getCampaignEntity(request.getCampaignId());
        User user = userService.getUser(request.getUserId());
        
        // 2. 基础校验
        if (!"ACTIVE".equals(campaign.getStatus())) {
            result.put("success", false);
            result.put("message", "活动未开始或已结束");
            return result;
        }
        
        if (!campaign.isActive()) {
            result.put("success", false);
            result.put("message", "不在活动有效期内");
            return result;
        }
        
        // 3. 库存检查（使用Redis）
        String stockKey = STOCK_KEY + campaign.getId();
        Long stock = (Long) redisTemplate.opsForValue().get(stockKey);
        if (stock == null) {
            // 初始化库存
            stock = (long) (campaign.getTotalStock() - campaign.getUsedStock());
            redisTemplate.opsForValue().set(stockKey, stock, 1, TimeUnit.HOURS);
        }
        
        if (campaign.getTotalStock() > 0 && stock <= 0) {
            result.put("success", false);
            result.put("message", "活动库存已用完");
            return result;
        }
        
        // 4. 参与次数检查（使用Redis计数）
        String countKey = PARTICIPATION_COUNT_KEY + request.getUserId() + ":" + request.getCampaignId();
        Long count = (Long) redisTemplate.opsForValue().get(countKey);
        if (count == null) {
            // 从数据库查询
            count = participationRepository.countByUserIdAndCampaignId(
                request.getUserId(), request.getCampaignId());
            redisTemplate.opsForValue().set(countKey, count, 1, TimeUnit.HOURS);
        }
        
        if (campaign.getParticipationLimit() > 0 && count >= campaign.getParticipationLimit()) {
            result.put("success", false);
            result.put("message", "已达到参与次数限制");
            return result;
        }
        
        // 5. 规则引擎校验
        RuleContext context = new RuleContext()
            .withUserId(user.getId())
            .withUserType(user.getUserType())
            .withUserRegisterTime(user.getRegisterTime())
            .withOrderAmount(request.getOrderAmount())
            .withProductId(request.getProductId())
            .withProductCategory(request.getProductCategory())
            .withChannel(request.getChannel());
        
        RuleResult ruleResult = ruleEngine.executeRules(campaign.getRules(), context);
        
        // 创建参与记录
        Participation participation = new Participation();
        participation.setCampaign(campaign);
        participation.setUser(user);
        participation.setOrderAmount(request.getOrderAmount());
        participation.setChannel(request.getChannel());
        
        if (!ruleResult.isPassed()) {
            participation.setStatus("FAILED");
            participation.setFailReason(ruleResult.getMessage());
            participationRepository.save(participation);
            
            result.put("success", false);
            result.put("message", ruleResult.getMessage());
            return result;
        }
        
        // 6. 扣减库存
        if (campaign.getTotalStock() > 0) {
            redisTemplate.opsForValue().decrement(stockKey);
            campaign.useStock();
        }
        
        // 7. 计算优惠
        BigDecimal finalAmount = request.getOrderAmount();
        BigDecimal discountAmount = ruleResult.getDiscountAmount();
        
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            finalAmount = finalAmount.subtract(discountAmount);
            if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
                finalAmount = BigDecimal.ZERO;
            }
        }
        
        // 8. 保存参与记录
        participation.setStatus("SUCCESS");
        participation.setDiscountAmount(discountAmount);
        participation.setFinalAmount(finalAmount);
        
        // 构建奖励内容
        Map<String, Object> reward = new HashMap<>();
        reward.put("campaignName", campaign.getName());
        reward.put("campaignType", campaign.getType());
        if (discountAmount != null) {
            reward.put("discountAmount", discountAmount);
        }
        if (ruleResult.getContext() != null) {
            reward.put("details", ruleResult.getContext());
        }
        
        try {
            participation.setRewardContent(objectMapper.writeValueAsString(reward));
        } catch (JsonProcessingException e) {
            participation.setRewardContent(reward.toString());
        }
        
        participationRepository.save(participation);
        
        // 9. 更新Redis计数
        redisTemplate.opsForValue().increment(countKey);
        
        // 10. 返回结果
        result.put("success", true);
        result.put("message", "参与成功");
        result.put("discountAmount", discountAmount);
        result.put("finalAmount", finalAmount);
        result.put("reward", reward);
        
        return result;
    }
    
    /**
     * 获取用户的参与记录
     */
    public List<Participation> getUserParticipations(Long userId) {
        return participationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * 获取活动的参与记录
     */
    public List<Participation> getCampaignParticipations(Long campaignId) {
        return participationRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId);
    }
    
    /**
     * 获取用户的参与次数
     */
    public long getParticipationCount(Long userId, Long campaignId) {
        String countKey = PARTICIPATION_COUNT_KEY + userId + ":" + campaignId;
        Long count = (Long) redisTemplate.opsForValue().get(countKey);
        if (count == null) {
            count = participationRepository.countByUserIdAndCampaignId(userId, campaignId);
            redisTemplate.opsForValue().set(countKey, count, 1, TimeUnit.HOURS);
        }
        return count;
    }
}
