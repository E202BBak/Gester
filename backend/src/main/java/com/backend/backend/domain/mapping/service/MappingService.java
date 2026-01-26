package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingListResponse;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
import com.backend.backend.domain.mapping.validator.MappingItemValidator;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MappingService {
    private final MappingMapper mappingMapper;
    private final MappingItemValidator validator;

    public List<MappingListResponse> userMappingList(int accountId){
        validator.validatePositiveId(accountId);

        List<MappingListResponse> mappingList = mappingMapper.findUserMappingList(accountId);

        if (mappingList == null || mappingList.isEmpty()) {
            throw new CustomException(ErrorCode.MAPPING_NOT_FOUND);
        }


        return mappingList;
    }

}
