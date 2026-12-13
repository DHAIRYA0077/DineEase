package utils;

import model.MenuItem;
import java.util.ArrayList;
import java.util.List;

/**
 * DSA Implementation: Searching Algorithms for Restaurant Menu Items.
 * Demonstrates:
 * 1. Binary Search - O(log N) lookup in price-sorted collections.
 * 2. Linear / Substring Search for partial name and category queries.
 */
public class MenuSearcher {

    /**
     * Binary Search to find a MenuItem with exact price in a list sorted by price.
     * Time Complexity: O(log N)
     *
     * @param priceSortedList list of MenuItems sorted in ascending order of price
     * @param targetPrice price to find
     * @return index in list if found, or -1 if not found
     */
    public static int binarySearchByPrice(List<MenuItem> priceSortedList, double targetPrice) {
        if (priceSortedList == null || priceSortedList.isEmpty()) {
            return -1;
        }

        int low = 0;
        int high = priceSortedList.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            double midPrice = priceSortedList.get(mid).getPrice();

            // Check within small epsilon for double comparison
            if (Math.abs(midPrice - targetPrice) < 0.001) {
                return mid;
            }

            if (midPrice < targetPrice) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Filters MenuItems matching name keyword or category substring.
     * Time Complexity: O(N)
     */
    public static List<MenuItem> searchByKeyword(List<MenuItem> items, String query) {
        List<MenuItem> results = new ArrayList<>();
        if (items == null) return results;
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(items);
        }

        String lowerQuery = query.trim().toLowerCase();
        for (MenuItem item : items) {
            if (item.getName().toLowerCase().contains(lowerQuery) ||
                item.getCategory().toLowerCase().contains(lowerQuery) ||
                (item.getDescription() != null && item.getDescription().toLowerCase().contains(lowerQuery))) {
                results.add(item);
            }
        }
        return results;
    }
}
