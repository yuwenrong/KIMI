package com.example.kimi.controller;

import com.example.kimi.dto.ApiResponse;
import com.example.kimi.dto.ParticipationRequest;
import com.example.kimi.entity.Participation;
import com.example.kimi.service.ParticipationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/participations")
public class ParticipationController {
    
    private final ParticipationService participationService;
    
    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }
    
    /**
     * 参与活动
     */
    @PostMapping
    public ApiResponse<Map<String, Object>> participate(@RequestBody ParticipationRequest request) {
        Map<String, Object> result = participationService.participate(request);
        
        boolean success = (Boolean) result.get("success");
        String message = (String) result.get("message");
        
        if (success) {
            return ApiResponse.success(message, result);
        } else {
            return ApiResponse.error(400, message);
        }
    }
    
    /**
     * 获取用户参与记录
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<Participation>> getUserParticipations(@PathVariable Long userId) {
        List<Participation> participations = participationService.getUserParticipations(userId);
        return ApiResponse.success(participations);
    }
    
    /**
     * 获取活动参与记录
     */
    @GetMapping("/campaign/{campaignId}")
    public ApiResponse<List<Participation>> getCampaignParticipations(@PathVariable Long campaignId) {
        List<Participation> participations = participationService.getCampaignParticipations(campaignId);
        return ApiResponse.success(participations);
    }
    
    /**
     * 获取用户参与次数
     */
    @GetMapping("/count")
    public ApiResponse<Long> getParticipationCount(@RequestParam Long userId, @RequestParam Long campaignId) {
        long count = participationService.getParticipationCount(userId, campaignId);
        return ApiResponse.success(count);
    }
}
