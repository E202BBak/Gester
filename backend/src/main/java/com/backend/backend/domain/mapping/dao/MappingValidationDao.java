package com.backend.backend.domain.mapping.dao;

import com.backend.backend.domain.mapping.entity.MappingValidation;
import com.backend.backend.domain.mapping.mapper.MappingValidationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingValidationDao {

    private final MappingValidationMapper mappingValidationMapper;

    public List<MappingValidation> findAll() {
        return mappingValidationMapper.findAll();
    }

    public Optional<MappingValidation> findById(Long id) {
        return Optional.ofNullable(mappingValidationMapper.findById(id));
    }

    public Optional<MappingValidation> findByMappingId(Long mappingId) {
        return Optional.ofNullable(mappingValidationMapper.findByMappingId(mappingId));
    }

    public int insert(MappingValidation mappingValidation) {
        return mappingValidationMapper.insert(mappingValidation);
    }

    public int update(MappingValidation mappingValidation) {
        return mappingValidationMapper.update(mappingValidation);
    }

    public int delete(Long id) {
        return mappingValidationMapper.delete(id);
    }
}