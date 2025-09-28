package com.agentinfo.repository;

import com.agentinfo.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    // 可以根据需要添加特定的查询方法
    
    // 根据区域查询代理（如果Agent实体有区域字段）
    // List<Agent> findByRegion(String region);
    
    // 统计特定区域的代理数量
    // @Query("SELECT COUNT(a) FROM Agent a WHERE a.region = ?1")
    // long countByRegion(String region);
}
