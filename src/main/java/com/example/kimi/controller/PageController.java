package com.example.kimi.controller;

import com.example.kimi.entity.User;
import com.example.kimi.service.CampaignService;
import com.example.kimi.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    
    private final CampaignService campaignService;
    private final UserService userService;
    
    public PageController(CampaignService campaignService, UserService userService) {
        this.campaignService = campaignService;
        this.userService = userService;
    }
    
    /**
     * 首页
     */
    @GetMapping("/")
    public String index(Model model) {
        // 初始化测试用户
        userService.initTestUsers();
        
        model.addAttribute("campaigns", campaignService.getAllCampaigns());
        model.addAttribute("users", userService.getAllUsers());
        return "index";
    }
    
    /**
     * 活动管理页面
     */
    @GetMapping("/campaigns/manage")
    public String campaignManage(Model model) {
        model.addAttribute("campaigns", campaignService.getAllCampaigns());
        return "campaign-manage";
    }
    
    /**
     * 用户参与页面
     */
    @GetMapping("/participate")
    public String participate(Model model) {
        model.addAttribute("campaigns", campaignService.getActiveCampaigns());
        model.addAttribute("users", userService.getAllUsers());
        return "participate";
    }
}
