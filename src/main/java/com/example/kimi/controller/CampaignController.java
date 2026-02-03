package com.example.kimi.controller;

import com.example.kimi.dto.ApiResponse;
import com.example.kimi.dto.CampaignDTO;
import com.example.kimi.service.CampaignService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {
    
    private final CampaignService campaignService;
    
    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }
    
    /**
     * 创建活动
     */
    @PostMapping
    public ApiResponse<CampaignDTO> createCampaign(@RequestBody CampaignDTO dto) {
        CampaignDTO created = campaignService.createCampaign(dto);
        return ApiResponse.success("活动创建成功", created);
    }
    
    /**
     * 更新活动
     */
    @PutMapping("/{id}")
    public ApiResponse<CampaignDTO> updateCampaign(@PathVariable Long id, @RequestBody CampaignDTO dto) {
        CampaignDTO updated = campaignService.updateCampaign(id, dto);
        return ApiResponse.success("活动更新成功", updated);
    }
    
    /**
     * 更新活动状态
     */
    @PutMapping("/{id}/status")
    public ApiResponse<CampaignDTO> updateStatus(@PathVariable Long id, @RequestParam String status) {
        CampaignDTO updated = campaignService.updateStatus(id, status);
        return ApiResponse.success("状态更新成功", updated);
    }
    
    /**
     * 删除活动
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ApiResponse.success("活动删除成功", null);
    }
    
    /**
     * 获取活动详情
     */
    @GetMapping("/{id}")
    public ApiResponse<CampaignDTO> getCampaign(@PathVariable Long id) {
        CampaignDTO campaign = campaignService.getCampaign(id);
        return ApiResponse.success(campaign);
    }
    
    /**
     * 获取所有活动
     */
    @GetMapping
    public ApiResponse<List<CampaignDTO>> getAllCampaigns() {
        List<CampaignDTO> campaigns = campaignService.getAllCampaigns();
        return ApiResponse.success(campaigns);
    }
    
    /**
     * 获取有效活动
     */
    @GetMapping("/active")
    public ApiResponse<List<CampaignDTO>> getActiveCampaigns() {
        List<CampaignDTO> campaigns = campaignService.getActiveCampaigns();
        return ApiResponse.success(campaigns);
    }
    
    /**
     * 根据状态获取活动
     */
    @GetMapping("/status/{status}")
    public ApiResponse<List<CampaignDTO>> getCampaignsByStatus(@PathVariable String status) {
        List<CampaignDTO> campaigns = campaignService.getCampaignsByStatus(status);
        return ApiResponse.success(campaigns);
    }
}
