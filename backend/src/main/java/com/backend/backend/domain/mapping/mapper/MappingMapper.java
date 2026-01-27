package com.backend.backend.domain.mapping.mapper;

import com.backend.backend.domain.mapping.dto.MappingListResponse;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MappingMapper {

    List<MappingListResponse> findUserMappingList(int accountId);
}
