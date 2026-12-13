package model;

public enum OrderStatus {
    PENDING,
    PREPARING,
    COMPLETED,
    CANCELLED;

    public static OrderStatus fromString(String text) {
        if (text == null) return PENDING;
        for (OrderStatus status : OrderStatus.values()) {
            if (status.name().equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return PENDING;
    }
}
