package com.backend.backend.domain.mapping.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MappingItemMapper {

    int deleteItem(@Param("itemId") int itemId);

    int changeItem(@Param("itemId") int itemId,@Param("gestureId") int gestureId,@Param("actionId") int actionId);
}
