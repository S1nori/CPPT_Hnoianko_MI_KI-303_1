package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Type-safe in-memory repository for domain records.
 *
 * @param <T> type of stored elements
 */
public final class Repository<T> {

    private final List<T> items = new ArrayList<>();

    /**
     * Adds a non-null item to the repository.
     *
     * @param item item to store
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Запис не може бути null"));
    }

    /**
     * Returns an unmodifiable snapshot of all stored items in insertion order.
     *
     * @return unmodifiable list of stored items
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Returns all stored items matching the given predicate.
     *
     * @param condition filter predicate accepting {@code T} or its supertype
     * @return unmodifiable list of matching items
     */
    public List<T> find(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Умова пошуку не може бути null");
        return items.stream()
                .filter(condition)
                .toList();
    }
}