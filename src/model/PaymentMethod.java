package model;

public enum PaymentMethod {
    CASH,
    UPI,
    CARD;

    public static PaymentMethod fromString(String text) {
        if (text == null) return CASH;
        for (PaymentMethod method : PaymentMethod.values()) {
            if (method.name().equalsIgnoreCase(text.trim())) {
                return method;
            }
        }
        return CASH;
    }
}
