package utils;

import model.MenuItem;
import java.util.ArrayList;
import java.util.List;

/**
 * DSA Implementation: Sorting Algorithms for Restaurant Menu Items.
 * Demonstrates:
 * 1. Merge Sort - O(N log N) Divide and Conquer algorithm.
 * 2. Ascending and Descending sort by Price.
 * 3. Alphabetical sort by Name.
 */
public class MenuSorter {

    public enum SortField {
        PRICE_ASC,
        PRICE_DESC,
        NAME_ASC,
        CATEGORY_ASC
    }

    /**
     * Sorts the provided list of MenuItems using Merge Sort.
     * Returns a new sorted ArrayList without mutating original list in-place if desired.
     */
    public static List<MenuItem> sort(List<MenuItem> items, SortField sortField) {
        if (items == null || items.size() <= 1) {
            return new ArrayList<>(items != null ? items : List.of());
        }

        List<MenuItem> copy = new ArrayList<>(items);
        mergeSort(copy, 0, copy.size() - 1, sortField);
        return copy;
    }

    private static void mergeSort(List<MenuItem> list, int left, int right, SortField sortField) {
        if (left < right) {
            int mid = left + (right - left) / 2;

            // Sort first and second halves
            mergeSort(list, left, mid, sortField);
            mergeSort(list, mid + 1, right, sortField);

            // Merge the sorted halves
            merge(list, left, mid, right, sortField);
        }
    }

    private static void merge(List<MenuItem> list, int left, int mid, int right, SortField sortField) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<MenuItem> leftList = new ArrayList<>(n1);
        List<MenuItem> rightList = new ArrayList<>(n2);

        for (int i = 0; i < n1; ++i) {
            leftList.add(list.get(left + i));
        }
        for (int j = 0; j < n2; ++j) {
            rightList.add(list.get(mid + 1 + j));
        }

        int i = 0, j = 0;
        int k = left;

        while (i < n1 && j < n2) {
            if (compareItems(leftList.get(i), rightList.get(j), sortField) <= 0) {
                list.set(k, leftList.get(i));
                i++;
            } else {
                list.set(k, rightList.get(j));
                j++;
            }
            k++;
        }

        while (i < n1) {
            list.set(k, leftList.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, rightList.get(j));
            j++;
            k++;
        }
    }

    private static int compareItems(MenuItem a, MenuItem b, SortField sortField) {
        switch (sortField) {
            case PRICE_ASC:
                return Double.compare(a.getPrice(), b.getPrice());
            case PRICE_DESC:
                return Double.compare(b.getPrice(), a.getPrice());
            case NAME_ASC:
                return a.getName().compareToIgnoreCase(b.getName());
            case CATEGORY_ASC:
                int catComp = a.getCategory().compareToIgnoreCase(b.getCategory());
                if (catComp != 0) return catComp;
                return a.getName().compareToIgnoreCase(b.getName());
            default:
                return 0;
        }
    }
}
