package com.labpro.controller.factory;

import com.labpro.controller.Parcel;
import com.labpro.controller.components.Dimension;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ParcelStatus;
import java.util.Set;

public class ParcelFactory {
    private static IntegerIdFactory idFactory = new IntegerIdFactory();

    public static Parcel createParcelFromRepo(Repository<Integer, Parcel> repo, Dimension d, Integer w, String it, ParcelStatus s){
        Parcel entry = new Parcel(0, d, w, it, s);
        entry.setParcelID(idFactory.generateId(repo.getAllIds()));
        return entry;
    }

    public static Parcel createParcelFromSet(Set<Integer> set, Dimension d, Integer w, String it, ParcelStatus s){
        Parcel entry = new Parcel(0, d, w, it, s);
        entry.setParcelID(idFactory.generateId(set));
        return entry;
    }
}
