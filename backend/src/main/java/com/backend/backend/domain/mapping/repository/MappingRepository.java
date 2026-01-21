package com.backend.backend.domain.mapping.repository;

import com.backend.backend.domain.mapping.dao.MappingDao;
import com.backend.backend.domain.mapping.entity.Mapping;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MappingRepository {

    private final MappingDao mappingDao;

    public List<Mapping> findAll() {
        return mappingDao.findAll();
    }

    public Optional<Mapping> findById(Long id) {
        return mappingDao.findById(id);
    }

    public List<Mapping> findByAccountId(Long accountId) {
        return mappingDao.findByAccountId(accountId);
    }

    public Optional<Mapping> findActiveByAccountId(Long accountId) {
        return mappingDao.findActiveByAccountId(accountId);
    }

    public Mapping save(Mapping mapping) {
        if (mapping.getId() == null) {
            mappingDao.insert(mapping);
        } else {
            mappingDao.update(mapping);
        }
        return mapping;
    }

    public void deleteById(Long id) {
        mappingDao.delete(id);
    }

    public boolean existsById(Long id) {
        return mappingDao.findById(id).isPresent();
    }
}