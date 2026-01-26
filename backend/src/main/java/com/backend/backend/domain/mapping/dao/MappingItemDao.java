package com.backend.backend.domain.mapping.dao;

import com.backend.backend.domain.mapping.entity.MappingItem;
import com.backend.backend.domain.mapping.mapper.MappingItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingItemDao {

    private final MappingItemMapper mappingItemMapper;

    public List<MappingItem> findAll() {
        return mappingItemMapper.findAll();
    }

    public Optional<MappingItem> findById(Long id) {
        return Optional.ofNullable(mappingItemMapper.findById(id));
    }

    public List<MappingItem> findByMappingId(Long mappingId) {
        return mappingItemMapper.findByMappingId(mappingId);
    }

    public int insert(MappingItem mappingItem) {
        return mappingItemMapper.insert(mappingItem);
    }

    public int update(MappingItem mappingItem) {
        return mappingItemMapper.update(mappingItem);
    }

    public int delete(Long id) {
        return mappingItemMapper.delete(id);
    }

    public int deleteByMappingId(Long mappingId) {
        return mappingItemMapper.deleteByMappingId(mappingId);
    }
}