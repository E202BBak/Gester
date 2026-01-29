package com.backend.backend.domain.mapping.dao;

import com.backend.backend.domain.mapping.entity.Mapping;
import com.backend.backend.domain.mapping.mapper.MappingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingDao {

    private final MappingMapper mappingMapper;

    public List<Mapping> findAll() {
        return mappingMapper.findAll();
    }

    public Optional<Mapping> findById(Long id) {
        return Optional.ofNullable(mappingMapper.findById(id));
    }

    public List<Mapping> findByAccountId(Long accountId) {
        return mappingMapper.findByAccountId(accountId);
    }

    public Optional<Mapping> findActiveByAccountId(Long accountId) {
        return Optional.ofNullable(mappingMapper.findActiveByAccountId(accountId));
    }

    public int insert(Mapping mapping) {
        return mappingMapper.insert(mapping);
    }

    public int update(Mapping mapping) {
        return mappingMapper.update(mapping);
    }

    public int delete(Long id) {
        return mappingMapper.delete(id);
    }
}
