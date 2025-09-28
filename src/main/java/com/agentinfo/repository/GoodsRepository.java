package com.agentinfo.repository;

import com.agentinfo.entity.Goods;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoodsRepository extends JpaRepository<Goods, Long> {
    Page<Goods> findByType(String type, Pageable pageable);
    List<Goods> findByType(String type);
    
    // 添加关键字搜索方法
    @Query("SELECT g FROM Goods g WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "g.name LIKE %:keyword% OR g.description LIKE %:keyword%)")
    Page<Goods> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    // 添加分类和关键字联合搜索方法
    @Query("SELECT g FROM Goods g WHERE " +
           "(:type IS NULL OR :type = '' OR g.type = :type) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "g.name LIKE %:keyword% OR g.description LIKE %:keyword%)")
    Page<Goods> findByTypeAndKeyword(@Param("type") String type, 
                                     @Param("keyword") String keyword, 
                                     Pageable pageable);
}
