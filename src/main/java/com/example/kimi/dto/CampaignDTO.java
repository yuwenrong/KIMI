package com.example.kimi.dto;

import com.example.kimi.entity.Rule;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 活动DTO
 */
public class CampaignDTO {
    
    private Long id;
    private String name;
    private String description;
    private String type;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime endTime;
    
    private Integer participationLimit;
    private Integer totalStock;
    private Integer usedStock;
    private List<RuleDTO> rules = new ArrayList<>();
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 计算属性
    private boolean active;
    private boolean hasStock;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public Integer getParticipationLimit() {
        return participationLimit;
    }
    
    public void setParticipationLimit(Integer participationLimit) {
        this.participationLimit = participationLimit;
    }
    
    public Integer getTotalStock() {
        return totalStock;
    }
    
    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }
    
    public Integer getUsedStock() {
        return usedStock;
    }
    
    public void setUsedStock(Integer usedStock) {
        this.usedStock = usedStock;
    }
    
    public List<RuleDTO> getRules() {
        return rules;
    }
    
    public void setRules(List<RuleDTO> rules) {
        this.rules = rules;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public boolean isHasStock() {
        return hasStock;
    }
    
    public void setHasStock(boolean hasStock) {
        this.hasStock = hasStock;
    }
}
