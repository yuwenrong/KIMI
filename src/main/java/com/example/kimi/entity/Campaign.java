package com.example.kimi.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 营销活动实体
 */
@Entity
@Table(name = "campaigns")
public class Campaign {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    /**
     * 活动类型: DISCOUNT-折扣, FULL_REDUCTION-满减, GIFT-赠品, POINTS-积分
     */
    @Column(nullable = false, length = 20)
    private String type;
    
    /**
     * 活动状态: DRAFT-草稿, ACTIVE-进行中, PAUSED-暂停, ENDED-已结束
     */
    @Column(nullable = false, length = 20)
    private String status = "DRAFT";
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
    
    /**
     * 参与次数限制: 0-不限制
     */
    @Column(name = "participation_limit")
    private Integer participationLimit = 0;
    
    /**
     * 总库存: -1-不限制
     */
    @Column(name = "total_stock")
    private Integer totalStock = -1;
    
    /**
     * 已使用库存
     */
    @Column(name = "used_stock")
    private Integer usedStock = 0;
    
    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Rule> rules = new ArrayList<>();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return "ACTIVE".equals(status) && 
               now.isAfter(startTime) && 
               now.isBefore(endTime);
    }
    
    public boolean hasStock() {
        return totalStock < 0 || usedStock < totalStock;
    }
    
    public void useStock() {
        if (totalStock > 0) {
            usedStock++;
        }
    }
    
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
    
    public List<Rule> getRules() {
        return rules;
    }
    
    public void setRules(List<Rule> rules) {
        this.rules = rules;
    }
    
    public void addRule(Rule rule) {
        rules.add(rule);
        rule.setCampaign(this);
    }
    
    public void removeRule(Rule rule) {
        rules.remove(rule);
        rule.setCampaign(null);
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
