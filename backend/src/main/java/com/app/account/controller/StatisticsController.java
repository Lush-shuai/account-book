package com.app.account.controller;

import com.app.account.dto.ApiResponse;
import com.app.account.dto.CategoryStatisticsDTO;
import com.app.account.dto.StatisticsOverviewDTO;
import com.app.account.dto.TrendDataDTO;
import com.app.account.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取统计概览
     */
    @GetMapping("/overview")
    public ApiResponse<StatisticsOverviewDTO> getOverview(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String type) {
        StatisticsOverviewDTO overview = statisticsService.getOverview(userId, startDate, endDate, type);
        return ApiResponse.success(overview);
    }
    
    /**
     * 获取分类统计排行
     */
    @GetMapping("/category")
    public ApiResponse<List<CategoryStatisticsDTO>> getCategoryStatistics(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam String type,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<CategoryStatisticsDTO> statistics = statisticsService.getCategoryStatistics(userId, startDate, endDate, type, limit);
        return ApiResponse.success(statistics);
    }
    
    /**
     * 获取趋势数据
     */
    @GetMapping("/trend")
    public ApiResponse<List<TrendDataDTO>> getTrendData(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "day") String periodType) {
        List<TrendDataDTO> trendData = statisticsService.getTrendData(userId, startDate, endDate, periodType);
        return ApiResponse.success(trendData);
    }
}
