package com.backend.backend.domain.mapping.repository;

import com.backend.backend.domain.mapping.dao.MappingItemDao;
import com.backend.backend.domain.mapping.entity.MappingItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingItemRepository {

    private final MappingItemDao mappingItemDao;

    public List<MappingItem> findAll() {
        return mappingItemDao.findAll();
    }

    public Optional<MappingItem> findById(Long id) {
        return mappingItemDao.findById(id);
    }

    public List<MappingItem> findByMappingId(Long mappingId) {
        return mappingItemDao.findByMappingId(mappingId);
    }

    public MappingItem save(MappingItem mappingItem) {
        if (mappingItem.getId() == null) {
            mappingItemDao.insert(mappingItem);
        } else {
            mappingItemDao.update(mappingItem);
        }
        return mappingItem;
    }

    public void deleteById(Long id) {
        mappingItemDao.delete(id);
    }

    public void deleteByMappingId(Long mappingId) {
        mappingItemDao.deleteByMappingId(mappingId);
    }

    public boolean existsById(Long id) {
        return mappingItemDao.findById(id).isPresent();
    }
}