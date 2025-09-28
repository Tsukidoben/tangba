package com.agentinfo.repository;

import com.agentinfo.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    // 获取普通用户与管理员之间的所有咨询消息
    @Query("SELECT c FROM Consultation c WHERE (c.senderId = :userId AND c.receiverId = :adminId) OR (c.senderId = :adminId AND c.receiverId = :userId) ORDER BY c.createTime ASC")
    List<Consultation> findUserConsultations(@Param("userId") Long userId, @Param("adminId") Long adminId);
    
    // 获取管理员相关的所有咨询消息
    @Query("SELECT c FROM Consultation c WHERE c.receiverId = :adminId OR c.senderId = :adminId ORDER BY c.createTime ASC")
    List<Consultation> findAdminConsultations(@Param("adminId") Long adminId);
    
    // 获取用户未读消息数量
    @Query("SELECT COUNT(c) FROM Consultation c WHERE c.receiverId = :userId AND c.isRead = false")
    long countUnreadByUserId(@Param("userId") Long userId);
    
    // 批量更新消息为已读状态，且只能更新发送给指定用户的消息
    @Modifying
    @Query("UPDATE Consultation c SET c.isRead = true WHERE c.id IN :ids AND c.receiverId = :userId")
    void markAsRead(@Param("ids") List<Long> ids, @Param("userId") Long userId);
}
