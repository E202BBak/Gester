package com.backend.backend.domain.mapping.repository;

import com.backend.backend.domain.mapping.dao.MappingValidationDao;
import com.backend.backend.domain.mapping.entity.MappingValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingValidationRepository {

    private final MappingValidationDao mappingValidationDao;

    public List<MappingValidation> findAll() {
        return mappingValidationDao.findAll();
    }

    public Optional<MappingValidation> findById(Long id) {
        return mappingValidationDao.findById(id);
    }

    public Optional<MappingValidation> findByMappingId(Long mappingId) {
        return mappingValidationDao.findByMappingId(mappingId);
    }

    public MappingValidation save(MappingValidation mappingValidation) {
        if (mappingValidation.getId() == null) {
            mappingValidationDao.insert(mappingValidation);
        } else {
            mappingValidationDao.update(mappingValidation);
        }
        return mappingValidation;
    }

    public void deleteById(Long id) {
        mappingValidationDao.delete(id);
    }

    public boolean existsById(Long id) {
        return mappingValidationDao.findById(id).isPresent();
    }
}