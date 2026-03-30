package com.labpro.interfaces;

public interface IDDeletable <ID, T extends Identifiable<ID>> {
    boolean deleteById(ID id);
}
