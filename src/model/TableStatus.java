package model;

public enum TableStatus {
    AVAILABLE,
    OCCUPIED;

    public static TableStatus fromString(String text) {
        if (text == null) return AVAILABLE;
        for (TableStatus status : TableStatus.values()) {
            if (status.name().equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return AVAILABLE;
    }
}
