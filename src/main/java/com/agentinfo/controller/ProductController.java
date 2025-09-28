package com.agentinfo.controller;

import com.agentinfo.entity.Goods;
import com.agentinfo.repository.GoodsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    @Autowired
    private GoodsRepository goodsRepository;

    // 获取汤粑列表
    @GetMapping
    public Map<String, Object> getProducts(
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "8") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Goods> goodsPage;
        if (category != null && !category.isEmpty() && keyword != null && !keyword.isEmpty()) {
            // 同时使用分类和关键字搜索
            goodsPage = goodsRepository.findByTypeAndKeyword(category, keyword, pageable);
        } else if (category != null && !category.isEmpty()) {
            // 根据分类筛选商品
            goodsPage = goodsRepository.findByType(category, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            // 根据关键字搜索商品
            goodsPage = goodsRepository.findByKeyword(keyword, pageable);
        } else {
            // 获取所有商品
            goodsPage = goodsRepository.findAll(pageable);
        }

        // 构造响应数据
        Map<String, Object> response = new HashMap<>();
        response.put("content", goodsPage.getContent());
        response.put("totalElements", goodsPage.getTotalElements());

        return response;
    }
    
    // 获取指定ID的商品详情
    @GetMapping("/{id}")
    public ResponseEntity<Goods> getProductById(@PathVariable Long id) {
        return goodsRepository.findById(id)
                .map(product -> ResponseEntity.ok().body(product))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    // 创建新商品
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Goods> createProduct(@RequestBody Goods goods) {
        // 确保创建新商品时不带有ID
        goods.setId(null);
        Goods savedGoods = goodsRepository.save(goods);
        return new ResponseEntity<>(savedGoods, HttpStatus.CREATED);
    }
    
    // 更新指定商品
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Goods> updateProduct(@PathVariable Long id, @RequestBody Goods goodsDetails) {
        return goodsRepository.findById(id)
                .map(goods -> {
                    goods.setName(goodsDetails.getName());
                    goods.setType(goodsDetails.getType());
                    goods.setDescription(goodsDetails.getDescription());
                    goods.setNew(goodsDetails.isNew());
                    goods.setImageUrl(goodsDetails.getImageUrl());
                    goods.setSpecification(goodsDetails.getSpecification());
                    goods.setShelfLife(goodsDetails.getShelfLife());
                    goods.setStorageMethod(goodsDetails.getStorageMethod());
                    goods.setDetail(goodsDetails.getDetail());
                    Goods updatedGoods = goodsRepository.save(goods);
                    return ResponseEntity.ok(updatedGoods);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    // 删除指定商品
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id, Authentication authentication) {
        System.out.println("User: " + authentication.getName() + " with roles: " + authentication.getAuthorities());
        return goodsRepository.findById(id)
                .map(goods -> {
                    goodsRepository.delete(goods);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
