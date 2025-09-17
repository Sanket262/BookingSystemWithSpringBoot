package com.example.service;

import com.example.dto.ResourceDto;
import com.example.entity.Resource;
import com.example.mapper.ResourceMapper;
import com.example.repository.ResourceRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ResourceService {

    private final ResourceRepository repo;
    private final ResourceMapper mapper;

    public ResourceService(ResourceRepository repo, ResourceMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public Page<ResourceDto> list(int page, int size, Sort sort) {
        Pageable p = PageRequest.of(page, size, sort);
        return repo.findAll(p).map(mapper::toDto);
    }

    public Optional<ResourceDto> get(Long id) {
        return repo.findById(id).map(mapper::toDto);
    }

    public ResourceDto create(ResourceDto dto) {
        Resource entity = mapper.toEntity(dto);
        Resource saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    public Optional<ResourceDto> update(Long id, ResourceDto dto) {
        return repo.findById(id).map(existing -> {
            existing.setName(dto.getName());
            existing.setType(dto.getType());
            existing.setDescription(dto.getDescription());
            existing.setCapacity(dto.getCapacity());
            existing.setActive(dto.isActive());
            repo.save(existing);
            return mapper.toDto(existing);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
