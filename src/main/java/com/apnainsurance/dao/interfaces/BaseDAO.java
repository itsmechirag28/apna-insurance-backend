package com.apnainsurance.dao.interfaces;

import java.util.List;
import java.util.Optional;

public interface BaseDAO<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean deleteById(ID id);
}
