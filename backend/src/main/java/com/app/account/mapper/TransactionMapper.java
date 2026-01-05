package com.app.account.mapper;

import com.app.account.dto.TransactionDTO;
import com.app.account.entity.Transaction;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
    
    @Select("SELECT t.*, c.name as category_name, c.icon as category_icon, c.color as category_color, " +
            "a.name as account_name, ta.name as to_account_name " +
            "FROM transaction t " +
            "LEFT JOIN category c ON t.category_id = c.id " +
            "LEFT JOIN account a ON t.account_id = a.id " +
            "LEFT JOIN account ta ON t.to_account_id = ta.id " +
            "WHERE t.id = #{id} AND t.user_id = #{userId} AND t.deleted = 0")
    TransactionDTO selectDetailById(@Param("id") Long id, @Param("userId") Long userId);
    
    @Select("<script>" +
            "SELECT t.*, c.name as category_name, c.icon as category_icon, c.color as category_color, " +
            "a.name as account_name, ta.name as to_account_name " +
            "FROM transaction t " +
            "LEFT JOIN category c ON t.category_id = c.id " +
            "LEFT JOIN account a ON t.account_id = a.id " +
            "LEFT JOIN account ta ON t.to_account_id = ta.id " +
            "WHERE t.user_id = #{userId} AND t.deleted = 0 " +
            "<if test='type != null and type != \"\"'>AND t.type = #{type}</if> " +
            "<if test='startDate != null'>AND t.transaction_date &gt;= #{startDate}</if> " +
            "<if test='endDate != null'>AND t.transaction_date &lt;= #{endDate}</if> " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (t.remark LIKE CONCAT('%', #{keyword}, '%') OR c.name LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if> " +
            "<if test='categoryId != null'>AND t.category_id = #{categoryId}</if> " +
            "ORDER BY t.transaction_date DESC, t.create_time DESC " +
            "</script>")
    List<TransactionDTO> selectListWithDetails(@Param("userId") Long userId,
                                                @Param("type") String type,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate,
                                                @Param("keyword") String keyword,
                                                @Param("categoryId") Long categoryId);
}
