package com.app.account.mapper;

import com.app.account.dto.CategoryStatisticsDTO;
import com.app.account.dto.TrendDataDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatisticsMapper {
    
    /**
     * 计算总收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM transaction " +
            "WHERE user_id = #{userId} AND type = 'income' " +
            "AND transaction_date >= #{startDate} AND transaction_date <= #{endDate} " +
            "AND deleted = 0")
    BigDecimal getTotalIncome(@Param("userId") Long userId,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);
    
    /**
     * 计算总支出
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM transaction " +
            "WHERE user_id = #{userId} AND type = 'expense' " +
            "AND transaction_date >= #{startDate} AND transaction_date <= #{endDate} " +
            "AND deleted = 0")
    BigDecimal getTotalExpense(@Param("userId") Long userId,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);
    
    /**
     * 计算交易笔数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM transaction " +
            "WHERE user_id = #{userId} " +
            "AND transaction_date &gt;= #{startDate} AND transaction_date &lt;= #{endDate} " +
            "AND deleted = 0 " +
            "<if test='type != null'>AND type = #{type}</if>" +
            "</script>")
    Integer getTransactionCount(@Param("userId") Long userId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("type") String type);
    
    /**
     * 获取分类统计
     */
    @Select("<script>" +
            "SELECT " +
            "t.category_id as categoryId, " +
            "c.name as categoryName, " +
            "c.icon as categoryIcon, " +
            "c.color as categoryColor, " +
            "SUM(t.amount) as amount, " +
            "COUNT(*) as count " +
            "FROM transaction t " +
            "LEFT JOIN category c ON t.category_id = c.id " +
            "WHERE t.user_id = #{userId} " +
            "AND t.type = #{type} " +
            "AND t.transaction_date &gt;= #{startDate} AND t.transaction_date &lt;= #{endDate} " +
            "AND t.deleted = 0 " +
            "AND t.category_id IS NOT NULL " +
            "GROUP BY t.category_id, c.name, c.icon, c.color " +
            "ORDER BY amount DESC " +
            "<if test='limit != null'>LIMIT #{limit}</if>" +
            "</script>")
    List<CategoryStatisticsDTO> getCategoryStatistics(@Param("userId") Long userId,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate,
                                                       @Param("type") String type,
                                                       @Param("limit") Integer limit);
    
    /**
     * 按日期获取趋势数据
     */
    @Select("SELECT " +
            "transaction_date as date, " +
            "SUM(CASE WHEN type = 'income' THEN amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END) as expense, " +
            "COUNT(*) as count " +
            "FROM transaction " +
            "WHERE user_id = #{userId} " +
            "AND transaction_date >= #{startDate} AND transaction_date <= #{endDate} " +
            "AND type IN ('income', 'expense') " +
            "AND deleted = 0 " +
            "GROUP BY transaction_date " +
            "ORDER BY transaction_date")
    List<TrendDataDTO> getTrendDataByDay(@Param("userId") Long userId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}
