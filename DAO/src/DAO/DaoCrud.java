package DAO;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD interface for Data Access Objects.
 * @param <T> The entity type.
 * @param <ID> The type of the entity's identifier.
 */
public interface DaoCrud<T, ID> {
    void add(T entity);
    Optional<T> read(ID id);
    void update(T entity);
    void delete(ID id);
    List<T> getAll();
}