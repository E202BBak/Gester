package com.backend.backend.domain.mapping.service;

import com.backend.backend.domain.mapping.dto.MappingItemUpdateRequest;
import com.backend.backend.domain.mapping.mapper.MappingItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MappingItemService {
    private final MappingItemMapper itemMapper;

    public int deleteMappingItem(int itemId){
        return itemMapper.deleteItem(itemId);
    }

    public int changeMappingItem(MappingItemUpdateRequest request){
        return itemMapper.changeItem(
                request.getMappingId().intValue(),
                request.getGestureId().intValue(),
                request.getActionId().intValue()
        );
    }
}
