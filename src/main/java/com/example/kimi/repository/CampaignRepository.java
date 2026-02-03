package com.example.kimi.repository;

import com.example.kimi.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    
    /**
     * 查找所有有效活动
     */
    @Query("SELECT c FROM Campaign c WHERE c.status = 'ACTIVE' " +
           "AND c.startTime <= :now AND c.endTime >= :now")
    List<Campaign> findActiveCampaigns(LocalDateTime now);
    
    /**
     * 根据类型查找活动
     */
    List<Campaign> findByTypeOrderByCreatedAtDesc(String type);
    
    /**
     * 根据状态查找活动
     */
    List<Campaign> findByStatusOrderByCreatedAtDesc(String status);
}
