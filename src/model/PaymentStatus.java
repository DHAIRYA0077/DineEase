package model;

public enum PaymentStatus {
    PENDING,
    PAID;

    public static PaymentStatus fromString(String text) {
        if (text == null) return PENDING;
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.name().equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return PENDING;
    }
}
