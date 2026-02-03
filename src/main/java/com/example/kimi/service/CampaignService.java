package com.example.kimi.service;

import com.example.kimi.dto.CampaignDTO;
import com.example.kimi.dto.RuleDTO;
import com.example.kimi.entity.Campaign;
import com.example.kimi.entity.Rule;
import com.example.kimi.repository.CampaignRepository;
import com.example.kimi.repository.RuleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class CampaignService {
    
    private final CampaignRepository campaignRepository;
    private final RuleRepository ruleRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String CAMPAIGN_CACHE_KEY = "campaign:";
    private static final long CACHE_TTL = 30; // 30分钟
    
    public CampaignService(CampaignRepository campaignRepository, 
                          RuleRepository ruleRepository,
                          RedisTemplate<String, Object> redisTemplate,
                          ObjectMapper objectMapper) {
        this.campaignRepository = campaignRepository;
        this.ruleRepository = ruleRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 创建活动
     */
    @Transactional
    public CampaignDTO createCampaign(CampaignDTO dto) {
        Campaign campaign = new Campaign();
        campaign.setName(dto.getName());
        campaign.setDescription(dto.getDescription());
        campaign.setType(dto.getType());
        campaign.setStatus(dto.getStatus());
        campaign.setStartTime(dto.getStartTime());
        campaign.setEndTime(dto.getEndTime());
        campaign.setParticipationLimit(dto.getParticipationLimit());
        campaign.setTotalStock(dto.getTotalStock());
        
        // 保存活动
        campaign = campaignRepository.save(campaign);
        
        // 保存规则
        if (dto.getRules() != null && !dto.getRules().isEmpty()) {
            for (RuleDTO ruleDTO : dto.getRules()) {
                Rule rule = new Rule();
                rule.setName(ruleDTO.getName());
                rule.setType(ruleDTO.getType());
                rule.setConfig(ruleDTO.getConfig());
                rule.setPriority(ruleDTO.getPriority());
                rule.setEnabled(ruleDTO.getEnabled());
                campaign.addRule(rule);
            }
            campaignRepository.save(campaign);
        }
        
        return convertToDTO(campaign);
    }
    
    /**
     * 更新活动
     */
    @Transactional
    public CampaignDTO updateCampaign(Long id, CampaignDTO dto) {
        Campaign campaign = campaignRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        campaign.setName(dto.getName());
        campaign.setDescription(dto.getDescription());
        campaign.setType(dto.getType());
        campaign.setStartTime(dto.getStartTime());
        campaign.setEndTime(dto.getEndTime());
        campaign.setParticipationLimit(dto.getParticipationLimit());
        campaign.setTotalStock(dto.getTotalStock());
        
        // 更新规则
        if (dto.getRules() != null) {
            campaign.getRules().clear();
            for (RuleDTO ruleDTO : dto.getRules()) {
                Rule rule = new Rule();
                rule.setName(ruleDTO.getName());
                rule.setType(ruleDTO.getType());
                rule.setConfig(ruleDTO.getConfig());
                rule.setPriority(ruleDTO.getPriority());
                rule.setEnabled(ruleDTO.getEnabled());
                campaign.addRule(rule);
            }
        }
        
        campaign = campaignRepository.save(campaign);
        
        // 清除缓存
        clearCampaignCache(id);
        
        return convertToDTO(campaign);
    }
    
    /**
     * 更新活动状态
     */
    @Transactional
    public CampaignDTO updateStatus(Long id, String status) {
        Campaign campaign = campaignRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        campaign.setStatus(status);
        campaign = campaignRepository.save(campaign);
        
        clearCampaignCache(id);
        
        return convertToDTO(campaign);
    }
    
    /**
     * 删除活动
     */
    @Transactional
    public void deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
        clearCampaignCache(id);
    }
    
    /**
     * 获取活动详情
     */
    public CampaignDTO getCampaign(Long id) {
        // 尝试从缓存获取
        String cacheKey = CAMPAIGN_CACHE_KEY + id;
        CampaignDTO cached = (CampaignDTO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        Campaign campaign = campaignRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        CampaignDTO dto = convertToDTO(campaign);
        
        // 存入缓存
        redisTemplate.opsForValue().set(cacheKey, dto, CACHE_TTL, TimeUnit.MINUTES);
        
        return dto;
    }
    
    /**
     * 获取活动实体（供内部使用）
     */
    public Campaign getCampaignEntity(Long id) {
        return campaignRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("活动不存在"));
    }
    
    /**
     * 获取所有活动
     */
    public List<CampaignDTO> getAllCampaigns() {
        return campaignRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取有效活动
     */
    public List<CampaignDTO> getActiveCampaigns() {
        return campaignRepository.findActiveCampaigns(LocalDateTime.now()).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 根据状态获取活动
     */
    public List<CampaignDTO> getCampaignsByStatus(String status) {
        return campaignRepository.findByStatusOrderByCreatedAtDesc(status).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 转换为DTO
     */
    private CampaignDTO convertToDTO(Campaign campaign) {
        CampaignDTO dto = new CampaignDTO();
        dto.setId(campaign.getId());
        dto.setName(campaign.getName());
        dto.setDescription(campaign.getDescription());
        dto.setType(campaign.getType());
        dto.setStatus(campaign.getStatus());
        dto.setStartTime(campaign.getStartTime());
        dto.setEndTime(campaign.getEndTime());
        dto.setParticipationLimit(campaign.getParticipationLimit());
        dto.setTotalStock(campaign.getTotalStock());
        dto.setUsedStock(campaign.getUsedStock());
        dto.setCreatedAt(campaign.getCreatedAt());
        
        // 计算属性
        dto.setActive(campaign.isActive());
        dto.setHasStock(campaign.hasStock());
        
        // 转换规则
        if (campaign.getRules() != null) {
            dto.setRules(campaign.getRules().stream()
                .map(r -> new RuleDTO(r.getId(), r.getName(), r.getType(), 
                    r.getConfig(), r.getPriority(), r.getEnabled()))
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private void clearCampaignCache(Long id) {
        redisTemplate.delete(CAMPAIGN_CACHE_KEY + id);
    }
}
