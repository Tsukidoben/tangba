package com.agentinfo.repository;

import com.agentinfo.entity.AgentApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AgentApplicationRepository extends JpaRepository<AgentApplication, Long> {
    // 根据联系电话查询申请记录
    List<AgentApplication> findByContact(String contact);

    // 根据申请人姓名查询申请记录
    List<AgentApplication> findByApplicantName(String applicantName);

    // 根据状态查询申请记录
    List<AgentApplication> findByStatus(String status);
    
    // 根据状态统计数量
    long countByStatus(String status);

    // 根据状态分页查询
    Page<AgentApplication> findByStatus(String status, Pageable pageable);

    // 根据关键字搜索（产品名称或申请人姓名）
    @Query("SELECT a FROM AgentApplication a WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "a.productName LIKE %:keyword% OR a.applicantName LIKE %:keyword%)")
    Page<AgentApplication> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 根据状态和关键字搜索
    @Query("SELECT a FROM AgentApplication a WHERE " +
           "(:status IS NULL OR :status = '' OR a.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "a.productName LIKE %:keyword% OR a.applicantName LIKE %:keyword%)")
    Page<AgentApplication> findByStatusAndKeyword(
        @Param("status") String status,
        @Param("keyword") String keyword,
        Pageable pageable);
        
    // 根据创建时间范围查询
    List<AgentApplication> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
    
    // 根据申请时间范围查询
    List<AgentApplication> findByApplyTimeBetween(LocalDateTime start, LocalDateTime end);
}
