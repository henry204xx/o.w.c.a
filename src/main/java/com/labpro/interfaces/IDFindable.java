package com.labpro.interfaces;

public interface IDFindable<ID, T extends Identifiable<ID>> {
    T findById(ID id);
}

