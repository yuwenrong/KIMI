package com.example.kimi.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动参与记录
 */
@Entity
@Table(name = "participations")
public class Participation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * 参与状态: SUCCESS-成功, FAILED-失败, PENDING-处理中
     */
    @Column(nullable = false, length = 20)
    private String status = "SUCCESS";
    
    /**
     * 失败原因
     */
    @Column(name = "fail_reason", length = 200)
    private String failReason;
    
    /**
     * 订单金额(用于满减等活动)
     */
    @Column(name = "order_amount", precision = 10, scale = 2)
    private BigDecimal orderAmount;
    
    /**
     * 优惠金额
     */
    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
    
    /**
     * 实际支付金额
     */
    @Column(name = "final_amount", precision = 10, scale = 2)
    private BigDecimal finalAmount;
    
    /**
     * 奖励内容(JSON格式)
     */
    @Column(name = "reward_content", columnDefinition = "TEXT")
    private String rewardContent;
    
    /**
     * 参与渠道: WEB-网页, APP-应用, MINI_PROGRAM-小程序
     */
    @Column(length = 20)
    private String channel;
    
    @Column(name = "participate_time")
    private LocalDateTime participateTime;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        participateTime = LocalDateTime.now();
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
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getFailReason() {
        return failReason;
    }
    
    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }
    
    public BigDecimal getOrderAmount() {
        return orderAmount;
    }
    
    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public BigDecimal getFinalAmount() {
        return finalAmount;
    }
    
    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }
    
    public String getRewardContent() {
        return rewardContent;
    }
    
    public void setRewardContent(String rewardContent) {
        this.rewardContent = rewardContent;
    }
    
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }
    
    public LocalDateTime getParticipateTime() {
        return participateTime;
    }
    
    public void setParticipateTime(LocalDateTime participateTime) {
        this.participateTime = participateTime;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
