package com.agentinfo.controller;

import com.agentinfo.repository.AgentRepository;
import com.agentinfo.repository.AgentApplicationRepository;
import com.agentinfo.entity.Agent;
import com.agentinfo.entity.AgentApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final AgentRepository agentRepository;
    private final AgentApplicationRepository applicationRepository;

    public StatisticsController(AgentRepository agentRepository,
                               AgentApplicationRepository applicationRepository) {
        this.agentRepository = agentRepository;
        this.applicationRepository = applicationRepository;
    }

    /**
     * 获取统计概览数据
     */
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        long agentCount = agentRepository.count();
        // 假设商品数量固定为24（根据实际需求可从商品表获取）
        int productCount = 24;
        long applicationCount = applicationRepository.count();
        long approvedCount = applicationRepository.countByStatus("APPROVED");

        Map<String, Object> overview = new HashMap<>();
        overview.put("agentCount", agentCount);
        overview.put("productCount", productCount);
        overview.put("applicationCount", applicationCount);
        overview.put("approvedCount", approvedCount);

        return overview;
    }

    /**
     * 获取申请趋势数据（最近30天）
     */
    @GetMapping("/application-trend")
    public List<Map<String, Object>> getApplicationTrend() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29);

        List<AgentApplication> applications = applicationRepository.findByCreateTimeBetween(
            startDate.atStartOfDay(),
            endDate.atStartOfDay().plusDays(1)
        );

        // 按日期分组统计
        Map<LocalDate, Long> dailyCounts = applications.stream()
            .collect(Collectors.groupingBy(
                app -> app.getApplyTime().toLocalDate(),
                Collectors.counting()
            ));

        // 构造30天的数据
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            dayData.put("count", dailyCounts.getOrDefault(date, 0L));
            trendData.add(dayData);
        }

        return trendData;
    }

    /**
     * 获取商品类别分布数据
     */
    @GetMapping("/product-category")
    public List<Map<String, Object>> getProductCategoryDistribution() {
        List<AgentApplication> applications = applicationRepository.findAll();

        // 按产品名称分组统计
        Map<String, Long> categoryCounts = applications.stream()
            .collect(Collectors.groupingBy(
                AgentApplication::getProductName,
                Collectors.counting()
            ));

        List<Map<String, Object>> categoryData = new ArrayList<>();
        categoryCounts.forEach((category, count) -> {
            Map<String, Object> data = new HashMap<>();
            data.put("category", category);
            data.put("count", count);
            categoryData.add(data);
        });

        return categoryData;
    }

    /**
     * 获取申请状态分布数据
     */
    @GetMapping("/application-status")
    public List<Map<String, Object>> getApplicationStatusDistribution() {
        List<AgentApplication> applications = applicationRepository.findAll();

        // 按状态分组统计
        Map<String, Long> statusCounts = applications.stream()
            .collect(Collectors.groupingBy(
                AgentApplication::getStatus,
                Collectors.counting()
            ));

        List<Map<String, Object>> statusData = new ArrayList<>();
        statusCounts.forEach((status, count) -> {
            Map<String, Object> data = new HashMap<>();
            data.put("status", status);
            data.put("count", count);
            statusData.add(data);
        });

        return statusData;
    }

    /**
     * 获取代理区域分布数据
     */
    @GetMapping("/agent-region")
    public List<Map<String, Object>> getAgentRegionDistribution() {
        List<AgentApplication> applications = applicationRepository.findAll();

        // 按区域分组统计
        Map<String, Long> regionCounts = applications.stream()
            .filter(app -> app.getRegion() != null && !app.getRegion().isEmpty())
            .collect(Collectors.groupingBy(
                AgentApplication::getRegion,
                Collectors.counting()
            ));

        List<Map<String, Object>> regionData = new ArrayList<>();
        regionCounts.forEach((region, count) -> {
            Map<String, Object> data = new HashMap<>();
            data.put("region", region);
            data.put("count", count);
            regionData.add(data);
        });

        return regionData;
    }
}
