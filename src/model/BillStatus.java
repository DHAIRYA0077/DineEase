package model;

public enum BillStatus {
    PENDING,
    PAID,
    CANCELLED;

    public static BillStatus fromString(String text) {
        if (text == null) return PENDING;
        for (BillStatus status : BillStatus.values()) {
            if (status.name().equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return PENDING;
    }
}
