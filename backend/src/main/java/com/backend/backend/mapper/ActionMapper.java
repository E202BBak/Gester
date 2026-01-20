package com.backend.backend.mapper;

import com.backend.backend.Entity.Action;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActionMapper {

    List<Action> findAll();
    Action findById(@Param("id") Long id);
    Action findByCode(@Param("code") String code);
    int insert(Action action);
    int update(Action action);
    int delete(@Param("id") Long id);
}
