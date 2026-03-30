package com.labpro.datahandler;
import com.labpro.interfaces.IDDeletable;
import com.labpro.interfaces.IDFindable;
import com.labpro.interfaces.Identifiable;

import java.util.*;

public class Repository<ID, T extends Identifiable<ID>> implements IDFindable<ID, T>, IDDeletable<ID, T> {
    private Map<ID, T> map;

    public Repository(){
        this.map = new HashMap<>();
    }

    public Repository(Map<ID, T> initialData) {
        assert initialData != null : "Initial data map cannot be null";
        this.map = new HashMap<>(initialData);
    }

    public Repository(List<T> initialData) {
        assert initialData != null : "Initial data list cannot be null";
        this.map = new HashMap<>();
        for (T item : initialData) {
            upsert(item);
        }
    }

    public Map<ID, T> getMap(){return map;}

    @Override
    public T findById(ID id) {
        assert id != null : "findById called with null ID";
        return map.get(id);
    }

    @Override
    public boolean deleteById(ID id) {
        assert id != null : "deleteById called with null ID";
        return map.remove(id) != null;
    }

    // Method to insert OR update an item based on its primary key
    public void upsert(T item) {
        assert item != null : "Cannot upsert a null item";
        assert item.getPrimaryKey() != null : "Item primary key cannot be null";
        map.put(item.getPrimaryKey(), item);
    }

    public List<T> getAllAsList() {
        return new ArrayList<>(map.values());
    }

    public Set<ID> getAllIds() {
        return new HashSet<>(map.keySet());
    }
}
