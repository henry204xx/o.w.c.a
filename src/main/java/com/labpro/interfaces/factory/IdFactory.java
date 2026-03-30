package com.labpro.interfaces.factory;

import java.util.*;

public interface IdFactory<ID> {
    ID generateId(Set<ID> existingIds);
}
