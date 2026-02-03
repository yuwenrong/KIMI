package com.example.kimi.repository;

import com.example.kimi.entity.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleRepository extends JpaRepository<Rule, Long> {
    
    List<Rule> findByCampaignIdOrderByPriorityAsc(Long campaignId);
}
