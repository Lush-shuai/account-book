package com.app.account.service;

import com.app.account.dto.CategoryStatisticsDTO;
import com.app.account.dto.StatisticsOverviewDTO;
import com.app.account.dto.TrendDataDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取统计概览
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param type 交易类型（可选：income/expense）
     * @return 统计概览
     */
    StatisticsOverviewDTO getOverview(Long userId, LocalDate startDate, LocalDate endDate, String type);
    
    /**
     * 获取分类统计排行
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param type 交易类型（income/expense）
     * @param limit 返回数量限制
     * @return 分类统计列表
     */
    List<CategoryStatisticsDTO> getCategoryStatistics(Long userId, LocalDate startDate, LocalDate endDate, String type, Integer limit);
    
    /**
     * 获取趋势数据
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param periodType 周期类型（day/week/month）
     * @return 趋势数据列表
     */
    List<TrendDataDTO> getTrendData(Long userId, LocalDate startDate, LocalDate endDate, String periodType);
}
