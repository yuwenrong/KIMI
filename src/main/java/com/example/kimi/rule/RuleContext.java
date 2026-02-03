package com.example.kimi.rule;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 规则上下文 - 存储规则判断所需的所有数据
 */
public class RuleContext {
    
    // 用户ID
    private Long userId;
    
    // 用户类型
    private String userType;
    
    // 用户注册时间
    private LocalDateTime userRegisterTime;
    
    // 订单金额
    private BigDecimal orderAmount;
    
    // 商品ID
    private Long productId;
    
    // 商品分类
    private String productCategory;
    
    // 参与渠道
    private String channel;
    
    // 当前时间
    private LocalDateTime currentTime;
    
    // 扩展属性
    private Map<String, Object> attributes = new HashMap<>();
    
    public RuleContext() {
        this.currentTime = LocalDateTime.now();
    }
    
    // 链式调用API
    public RuleContext withUserId(Long userId) {
        this.userId = userId;
        return this;
    }
    
    public RuleContext withUserType(String userType) {
        this.userType = userType;
        return this;
    }
    
    public RuleContext withUserRegisterTime(LocalDateTime registerTime) {
        this.userRegisterTime = registerTime;
        return this;
    }
    
    public RuleContext withOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
        return this;
    }
    
    public RuleContext withProductId(Long productId) {
        this.productId = productId;
        return this;
    }
    
    public RuleContext withProductCategory(String category) {
        this.productCategory = category;
        return this;
    }
    
    public RuleContext withChannel(String channel) {
        this.channel = channel;
        return this;
    }
    
    public RuleContext withAttribute(String key, Object value) {
        this.attributes.put(key, value);
        return this;
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    public LocalDateTime getUserRegisterTime() {
        return userRegisterTime;
    }
    
    public void setUserRegisterTime(LocalDateTime userRegisterTime) {
        this.userRegisterTime = userRegisterTime;
    }
    
    public BigDecimal getOrderAmount() {
        return orderAmount;
    }
    
    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductCategory() {
        return productCategory;
    }
    
    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }
    
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }
    
    public LocalDateTime getCurrentTime() {
        return currentTime;
    }
    
    public void setCurrentTime(LocalDateTime currentTime) {
        this.currentTime = currentTime;
    }
    
    public Map<String, Object> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
    
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key) {
        return (T) attributes.get(key);
    }
}
