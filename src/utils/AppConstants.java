package utils;

import java.awt.Color;
import java.awt.Font;

/**
 * System-wide constants for styling, themes, colors, and configuration.
 */
public class AppConstants {
    public static final String APP_TITLE = "DineEase – Restaurant Management System";
    public static final String RESTAURANT_NAME = "DINEEASE RESTAURANT";
    public static final String RESTAURANT_TAGLINE = "Finest Dining & Exceptional Hospitality";
    public static final String RESTAURANT_ADDRESS = "102, Prime Avenue, Commercial Hub, City Centre";
    public static final String RESTAURANT_PHONE = "+91 98765 43210";
    public static final String RESTAURANT_GSTIN = "27AABCG1234F1Z5";
    public static final String CURRENCY_SYMBOL = "₹";

    // Theme Colors
    public static final Color COLOR_SIDEBAR = new Color(24, 32, 54);           // Rich dark navy
    public static final Color COLOR_SIDEBAR_HOVER = new Color(38, 48, 76);     // Lighter navy hover
    public static final Color COLOR_SIDEBAR_ACTIVE = new Color(59, 130, 246);  // Accent blue
    public static final Color COLOR_BACKGROUND = new Color(248, 250, 252);     // Light clean slate
    public static final Color COLOR_CARD_BG = Color.WHITE;
    public static final Color COLOR_CARD_BORDER = new Color(226, 232, 240);    // Subtle border
    public static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42);      // Slate 900
    public static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);     // Slate 500
    public static final Color COLOR_TEXT_LIGHT = new Color(241, 245, 249);

    // Accent Colors
    public static final Color COLOR_PRIMARY = new Color(37, 99, 235);          // Blue 600
    public static final Color COLOR_PRIMARY_HOVER = new Color(29, 78, 216);    // Blue 700
    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);         // Emerald 500
    public static final Color COLOR_WARNING = new Color(245, 158, 11);         // Amber 500
    public static final Color COLOR_DANGER = new Color(239, 68, 68);           // Rose 500

    // Fonts
    public static final Font FONT_HEADER_LARGE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_REGULAR_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_CARD_METRIC = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_RECEIPT = new Font("Courier New", Font.PLAIN, 12);
    public static final Font FONT_RECEIPT_BOLD = new Font("Courier New", Font.BOLD, 12);
}
