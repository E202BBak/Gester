package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingListResponse;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MappingService {
    private final MappingMapper mappingMapper;

    public List<MappingListResponse> userMappingList(int accountId){
        return mappingMapper.findUserMappingList(accountId);
    }

}
