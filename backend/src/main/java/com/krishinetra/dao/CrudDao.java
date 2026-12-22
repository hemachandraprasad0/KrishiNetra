package com.krishinetra.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO interface (Advanced Java: generics + interface).
 */
public interface CrudDao<T, ID> {
    ID save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean deleteById(ID id);
}
