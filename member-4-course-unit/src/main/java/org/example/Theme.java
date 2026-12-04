package org.example;

import java.awt.Color;
import java.awt.Font;

public class Theme {

    // Background colors

    public static final Color BG =
            new Color(7, 11, 24);

    public static final Color SIDEBAR =
            new Color(11, 18, 37);

    public static final Color PANEL =
            new Color(17, 28, 53);

    public static final Color PANEL_LIGHT =
            new Color(23, 38, 68);

    //  Accent colours

    public static final Color ACCENT =
            new Color(0, 229, 255);

    public static final Color ACCENT_DARK =
            new Color(0, 160, 190);

    public static final Color BLUE =
            new Color(71, 123, 255);

    public static final Color PURPLE =
            new Color(139, 92, 246);

    // Text colours

    public static final Color TEXT =
            new Color(234, 246, 255);

    public static final Color MUTED =
            new Color(130, 149, 181);

    public static final Color DISABLED =
            new Color(75, 91, 119);

    // Borders and effect

    public static final Color BORDER =
            new Color(36, 54, 83);

    public static final Color GLOW =
            new Color(0, 229, 255, 45);

    public static final Color SUCCESS =
            new Color(46, 213, 153);

    public static final Color DANGER =
            new Color(255, 95, 126);

    public static final Color WARNING =
            new Color(255, 190, 85);

    // Typography

    public static final Font BRAND =
            new Font("SansSerif", Font.BOLD, 22);

    public static final Font TITLE =
            new Font("SansSerif", Font.BOLD, 25);

    public static final Font SUBTITLE =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font HEADING =
            new Font("SansSerif", Font.BOLD, 17);

    public static final Font BASE =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font SMALL =
            new Font("SansSerif", Font.PLAIN, 12);

    public static final Font BUTTON =
            new Font("SansSerif", Font.BOLD, 13);

    //  UI dimensions

    public static final int RADIUS_SMALL = 10;

    public static final int RADIUS_MEDIUM = 16;

    public static final int RADIUS_LARGE = 22;

    public static final int SIDEBAR_EXPANDED_WIDTH = 240;

    public static final int SIDEBAR_COLLAPSED_WIDTH = 75;

    private Theme() {

    }
}