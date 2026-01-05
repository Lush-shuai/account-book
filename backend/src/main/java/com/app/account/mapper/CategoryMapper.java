package com.app.account.mapper;

import com.app.account.entity.Category;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    @Select("SELECT COUNT(*) FROM transaction WHERE category_id = #{categoryId}")
    Long countUsage(Long categoryId);
}
