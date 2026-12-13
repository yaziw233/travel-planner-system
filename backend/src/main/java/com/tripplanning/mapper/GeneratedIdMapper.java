package com.tripplanning.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GeneratedIdMapper {

    // Call immediately after the insert, inside the same Spring transaction.
    @Select("SELECT LAST_INSERT_ID()")
    long lastInsertId();
}
