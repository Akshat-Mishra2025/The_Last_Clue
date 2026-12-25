package data;

import exception.DataAccessException;
import java.util.List;

/** Generic storage contract: the GUI never knows if it is talking to a file or a database. */
public interface Repository<T> {
    void add(T item) throws DataAccessException;
    List<T> findAll() throws DataAccessException;
    boolean delete(int id) throws DataAccessException;
}
