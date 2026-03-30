package com.labpro.controller.factory;

import com.labpro.interfaces.factory.IdFactory;
import java.util.Set;

public class IntegerIdFactory implements IdFactory<Integer> {
    public Integer generateId(Set<Integer> existingIds){
        int id = 1;
        while (existingIds.contains(id)) {
            id++;
        }
        return id;
    }
}
