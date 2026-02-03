package com.example.kimi.repository;

import com.example.kimi.entity.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    
    /**
     * 统计用户参与某活动的次数
     */
    @Query("SELECT COUNT(p) FROM Participation p WHERE p.user.id = :userId AND p.campaign.id = :campaignId AND p.status = 'SUCCESS'")
    Long countByUserIdAndCampaignId(Long userId, Long campaignId);
    
    /**
     * 查找用户的参与记录
     */
    List<Participation> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 查找活动的参与记录
     */
    List<Participation> findByCampaignIdOrderByCreatedAtDesc(Long campaignId);
}
