package com.group3.fesnews.model;

public enum CategoryEnum {
    TRADITIONAL("Truyền thống"),
    SPIRITUAL("Tâm linh"),
    HISTORICAL("Lịch sử"),
    TOURISM("Du lịch"),
    FOOD("Ẩm thực"),
    MUSIC("Âm nhạc"),
    EXHIBITION("Triển lãm");

    private final String displayName;

    CategoryEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
