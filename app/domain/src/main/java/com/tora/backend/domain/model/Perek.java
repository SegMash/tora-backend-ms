package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class Perek {
    PerekType perekType;
    Map<PasukType,Pasuk> pasukMap=new LinkedHashMap<>();

    public Perek(PerekType perekType) {
        this.perekType = perekType;
    }

    public PerekType getPerekType() {
        return perekType;
    }

    public void setPerekType(PerekType perekType) {
        this.perekType = perekType;
    }

    public Map<PasukType, Pasuk> getPasukMap() {
        return pasukMap;
    }

    public void setPasukMap(Map<PasukType, Pasuk> pasukMap) {
        this.pasukMap = pasukMap;
    }

    public void addPasuk(Pasuk pasuk) {
        this.pasukMap.put(pasuk.getPasukType(),pasuk);
    }

    public Pasuk getPasuk(PasukType pasukType) {
        return this.pasukMap.get(pasukType);
    }

    @Override
    public String toString() {
        StringBuilder sb=new StringBuilder();
        for (Pasuk pasuk : pasukMap.values()) {
            sb.append("\t\t").append(pasuk.getPasukType()).append('\n').append(pasuk).append('\n');
        }
        return sb.toString();
    }

}
