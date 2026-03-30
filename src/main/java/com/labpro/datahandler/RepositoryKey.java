package com.labpro.datahandler;

public class RepositoryKey<T> {
    private final Class<T> type;

    public RepositoryKey(Class<T> type) {
        this.type = type;
    }

    public Class<T> getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RepositoryKey<?> other)) return false;
        return type.equals(other.type);
    }

    @Override
    public int hashCode() {
        return type.hashCode();
    }
}

