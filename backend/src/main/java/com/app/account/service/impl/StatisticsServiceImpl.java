package com.app.account.service.impl;

import com.app.account.dto.CategoryStatisticsDTO;
import com.app.account.dto.StatisticsOverviewDTO;
import com.app.account.dto.TrendDataDTO;
import com.app.account.mapper.StatisticsMapper;
import com.app.account.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final StatisticsMapper statisticsMapper;
    
    @Override
    public StatisticsOverviewDTO getOverview(Long userId, LocalDate startDate, LocalDate endDate, String type) {
        StatisticsOverviewDTO overview = new StatisticsOverviewDTO();
        
        if (type == null || type.isEmpty()) {
            // 获取总收入和总支出
            BigDecimal totalIncome = statisticsMapper.getTotalIncome(userId, startDate, endDate);
            BigDecimal totalExpense = statisticsMapper.getTotalExpense(userId, startDate, endDate);
            
            overview.setTotalIncome(totalIncome);
            overview.setTotalExpense(totalExpense);
            overview.setBalance(totalIncome.subtract(totalExpense));
            overview.setTransactionCount(statisticsMapper.getTransactionCount(userId, startDate, endDate, null));
        } else if ("income".equals(type)) {
            BigDecimal totalIncome = statisticsMapper.getTotalIncome(userId, startDate, endDate);
            overview.setTotalIncome(totalIncome);
            overview.setTotalExpense(BigDecimal.ZERO);
            overview.setBalance(totalIncome);
            overview.setTransactionCount(statisticsMapper.getTransactionCount(userId, startDate, endDate, "income"));
        } else if ("expense".equals(type)) {
            BigDecimal totalExpense = statisticsMapper.getTotalExpense(userId, startDate, endDate);
            overview.setTotalIncome(BigDecimal.ZERO);
            overview.setTotalExpense(totalExpense);
            overview.setBalance(totalExpense.negate());
            overview.setTransactionCount(statisticsMapper.getTransactionCount(userId, startDate, endDate, "expense"));
        }
        
        return overview;
    }
    
    @Override
    public List<CategoryStatisticsDTO> getCategoryStatistics(Long userId, LocalDate startDate, LocalDate endDate, String type, Integer limit) {
        List<CategoryStatisticsDTO> statistics = statisticsMapper.getCategoryStatistics(userId, startDate, endDate, type, limit);
        
        // 计算总金额用于百分比计算
        BigDecimal totalAmount = statistics.stream()
            .map(CategoryStatisticsDTO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 计算每个分类的百分比
        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            for (CategoryStatisticsDTO stat : statistics) {
                BigDecimal percentage = stat.getAmount()
                    .divide(totalAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
                stat.setPercentage(percentage);
            }
        }
        
        return statistics;
    }
    
    @Override
    public List<TrendDataDTO> getTrendData(Long userId, LocalDate startDate, LocalDate endDate, String periodType) {
        if ("day".equals(periodType)) {
            return getTrendDataByDay(userId, startDate, endDate);
        } else if ("week".equals(periodType)) {
            return getTrendDataByWeek(userId, startDate, endDate);
        } else if ("month".equals(periodType)) {
            return getTrendDataByMonth(userId, startDate, endDate);
        }
        return getTrendDataByDay(userId, startDate, endDate);
    }
    
    private List<TrendDataDTO> getTrendDataByDay(Long userId, LocalDate startDate, LocalDate endDate) {
        List<TrendDataDTO> rawData = statisticsMapper.getTrendDataByDay(userId, startDate, endDate);
        
        // 创建日期到数据的映射
        Map<String, TrendDataDTO> dataMap = rawData.stream()
            .collect(Collectors.toMap(TrendDataDTO::getDate, data -> data));
        
        // 填充所有日期（包括没有交易的日期）
        List<TrendDataDTO> result = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            String dateStr = current.toString();
            TrendDataDTO data = dataMap.getOrDefault(dateStr, createEmptyTrendData(dateStr));
            result.add(data);
            current = current.plusDays(1);
        }
        
        return result;
    }
    
    private List<TrendDataDTO> getTrendDataByWeek(Long userId, LocalDate startDate, LocalDate endDate) {
        List<TrendDataDTO> dailyData = statisticsMapper.getTrendDataByDay(userId, startDate, endDate);
        
        Map<String, TrendDataDTO> weeklyMap = new HashMap<>();
        for (TrendDataDTO data : dailyData) {
            LocalDate date = LocalDate.parse(data.getDate());
            // 计算ISO周数
            int weekOfYear = date.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            String weekKey = date.getYear() + "-W" + String.format("%02d", weekOfYear);
            
            TrendDataDTO weekData = weeklyMap.computeIfAbsent(weekKey, k -> {
                TrendDataDTO newData = new TrendDataDTO();
                newData.setDate(weekKey);
                newData.setIncome(BigDecimal.ZERO);
                newData.setExpense(BigDecimal.ZERO);
                newData.setCount(0);
                return newData;
            });
            
            weekData.setIncome(weekData.getIncome().add(data.getIncome()));
            weekData.setExpense(weekData.getExpense().add(data.getExpense()));
            weekData.setCount(weekData.getCount() + data.getCount());
        }
        
        return new ArrayList<>(weeklyMap.values());
    }
    
    private List<TrendDataDTO> getTrendDataByMonth(Long userId, LocalDate startDate, LocalDate endDate) {
        List<TrendDataDTO> dailyData = statisticsMapper.getTrendDataByDay(userId, startDate, endDate);
        
        Map<String, TrendDataDTO> monthlyMap = new HashMap<>();
        for (TrendDataDTO data : dailyData) {
            LocalDate date = LocalDate.parse(data.getDate());
            String monthKey = date.getYear() + "-" + String.format("%02d", date.getMonthValue());
            
            TrendDataDTO monthData = monthlyMap.computeIfAbsent(monthKey, k -> {
                TrendDataDTO newData = new TrendDataDTO();
                newData.setDate(monthKey);
                newData.setIncome(BigDecimal.ZERO);
                newData.setExpense(BigDecimal.ZERO);
                newData.setCount(0);
                return newData;
            });
            
            monthData.setIncome(monthData.getIncome().add(data.getIncome()));
            monthData.setExpense(monthData.getExpense().add(data.getExpense()));
            monthData.setCount(monthData.getCount() + data.getCount());
        }
        
        return new ArrayList<>(monthlyMap.values());
    }
    
    private TrendDataDTO createEmptyTrendData(String date) {
        TrendDataDTO data = new TrendDataDTO();
        data.setDate(date);
        data.setIncome(BigDecimal.ZERO);
        data.setExpense(BigDecimal.ZERO);
        data.setCount(0);
        return data;
    }
}
