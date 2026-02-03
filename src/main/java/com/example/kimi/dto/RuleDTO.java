package com.example.kimi.dto;

/**
 * 规则DTO
 */
public class RuleDTO {
    
    private Long id;
    private String name;
    private String type;
    private String config;
    private Integer priority;
    private Boolean enabled;
    
    public RuleDTO() {}
    
    public RuleDTO(Long id, String name, String type, String config, Integer priority, Boolean enabled) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.config = config;
        this.priority = priority;
        this.enabled = enabled;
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
