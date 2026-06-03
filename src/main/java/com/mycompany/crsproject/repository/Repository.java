package com.mycompany.crsproject.repository;

import java.util.List;

public interface Repository<T> {

    // load all stored entities of a specific type
    List<T> findAll();

    // overwrite file storage with full list (used after add/update operations)
    void saveAll(List<T> entities);

    // append one entity and persist
    void add(T entity);
}
