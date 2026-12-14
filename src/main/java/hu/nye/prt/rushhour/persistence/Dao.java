package hu.nye.prt.rushhour.persistence;

import java.util.List;
import java.util.Optional;

/**
 * Generic Data Access Object: stores items of type T under a name (DAO pattern).
 * The rest of the program uses only this interface and never sees SQL.
 *
 * @param <T> the type of stored item
 */
public interface Dao<T> {

    /**
     * Saves an item, replacing any item with the same name.
     *
     * @param name the name to store it under
     * @param item the item
     * @throws PersistenceException if the storage fails
     */
    void save(String name, T item);

    /**
     * Loads an item by name.
     *
     * @param name the name it was saved under
     * @return the item, or empty if there is none with that name
     * @throws PersistenceException if the storage fails
     */
    Optional<T> findByName(String name);

    /**
     * Lists the names of all saved items.
     *
     * @return the names in alphabetical order
     * @throws PersistenceException if the storage fails
     */
    List<String> names();
}
