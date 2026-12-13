package utils;

import model.OrderItem;
import java.util.Stack;

/**
 * DSA Implementation: Stack-based Undo mechanism for Order modifications.
 * Demonstrates:
 * 1. LIFO (Last-In-First-Out) behavior of Stack.
 * 2. Real-world application of DSA in order editing.
 */
public class OrderActionStack {

    public enum ActionType {
        ADD,
        REMOVE,
        UPDATE_QTY
    }

    public static class OrderAction {
        private final ActionType type;
        private final OrderItem item;
        private final int previousQuantity;
        private final int newQuantity;

        public OrderAction(ActionType type, OrderItem item, int previousQuantity, int newQuantity) {
            this.type = type;
            this.item = item;
            this.previousQuantity = previousQuantity;
            this.newQuantity = newQuantity;
        }

        public ActionType getType() { return type; }
        public OrderItem getItem() { return item; }
        public int getPreviousQuantity() { return previousQuantity; }
        public int getNewQuantity() { return newQuantity; }

        @Override
        public String toString() {
            return String.format("Action[%s: %s (Prev: %d -> New: %d)]",
                    type, item.getItemName(), previousQuantity, newQuantity);
        }
    }

    private final Stack<OrderAction> actionStack = new Stack<>();

    public void recordAdd(OrderItem item) {
        actionStack.push(new OrderAction(ActionType.ADD, item, 0, item.getQuantity()));
    }

    public void recordRemove(OrderItem item) {
        actionStack.push(new OrderAction(ActionType.REMOVE, item, item.getQuantity(), 0));
    }

    public void recordQuantityChange(OrderItem item, int oldQty, int newQty) {
        actionStack.push(new OrderAction(ActionType.UPDATE_QTY, item, oldQty, newQty));
    }

    public boolean hasActions() {
        return !actionStack.isEmpty();
    }

    public OrderAction popLastAction() {
        if (actionStack.isEmpty()) {
            return null;
        }
        return actionStack.pop();
    }

    public OrderAction peekLastAction() {
        if (actionStack.isEmpty()) {
            return null;
        }
        return actionStack.peek();
    }

    public void clear() {
        actionStack.clear();
    }

    public int size() {
        return actionStack.size();
    }
}
