package com.invenico.maas.commons.service;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.commons.jpa.CustomSpecificationTemplateImplBuilder;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;

public abstract class ReadBaseServiceImpl<T> implements ReadBaseService<T> {

    protected final BaseRepository<T> repository;

    public ReadBaseServiceImpl(BaseRepository<T> repository) {
        this.repository = repository;
    }

    public T findById(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Record not found for the given id : " + id));
    }

    @Transactional
    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("You can not delete this record is might be used by another record");
        }
    }

    public Page<T> findAll(Pageable pageable, String searchQuery) {
        if (Objects.isNull(searchQuery)) {
            return this.repository.findAll(pageable);
        } else {
            Specification<T> spec = (new CustomSpecificationTemplateImplBuilder<T>())
                    .buildSpecification(searchQuery);
            return this.repository.findAll(spec, pageable);
        }
    }

    public Collection<T> findAll() {
        return this.repository.findAll();
    }

}
