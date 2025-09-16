package com.medkit.app.data.db.model;

public enum UnitType {
    PILLS,   // таблетки
    TUBES,   // тюбики
    PIECES;  // штуки

    public static UnitType fromString(String v) {
        if (v == null) return PIECES;
        try { return UnitType.valueOf(v); } catch (Exception e) { return PIECES; }
    }
}
