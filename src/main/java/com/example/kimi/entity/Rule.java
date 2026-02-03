package com.example.kimi.entity;

import javax.persistence.*;

/**
 * 规则实体 - 存储规则的JSON配置
 */
@Entity
@Table(name = "rules")
public class Rule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;
    
    /**
     * 规则名称
     */
    @Column(nullable = false, length = 50)
    private String name;
    
    /**
     * 规则类型: TIME-时间规则, AMOUNT-金额规则, USER_TYPE-用户类型规则, 
     * PRODUCT-商品规则, CHANNEL-渠道规则, CUSTOM-自定义规则
     */
    @Column(nullable = false, length = 30)
    private String type;
    
    /**
     * 规则配置(JSON格式)
     */
    @Column(name = "config", columnDefinition = "TEXT")
    private String config;
    
    /**
     * 优先级: 数字越小优先级越高
     */
    @Column(name = "priority")
    private Integer priority = 0;
    
    /**
     * 是否启用
     */
    @Column(name = "enabled")
    private Boolean enabled = true;
    
    public Rule() {}
    
    public Rule(String name, String type, String config) {
        this.name = name;
        this.type = type;
        this.config = config;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Campaign getCampaign() {
        return campaign;
    }
    
    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getConfig() {
        return config;
    }
    
    public void setConfig(String config) {
        this.config = config;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
