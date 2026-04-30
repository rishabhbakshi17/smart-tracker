package tracker.ui;

import java.awt.*;

public class Theme {
    public static final Color BG_DARK     = new Color(13, 17, 30);
    public static final Color BG_CARD     = new Color(22, 28, 48);
    public static final Color BG_PANEL    = new Color(18, 23, 40);
    public static final Color ACCENT_BLUE = new Color(88, 166, 255);
    public static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    public static final Color ACCENT_CYAN = new Color(34, 211, 238);
    public static final Color SUCCESS     = new Color(52, 211, 153);
    public static final Color WARNING     = new Color(251, 191, 36);
    public static final Color DANGER      = new Color(248, 113, 113);
    public static final Color TEXT_PRIMARY  = new Color(241, 245, 249);
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    public static final Color BORDER      = new Color(30, 41, 59);

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BADGE  = new Font("Segoe UI", Font.BOLD, 10);

    public static Color priorityColor(tracker.model.Assignment.Priority p) {
        return switch(p) {
            case LOW    -> SUCCESS;
            case MEDIUM -> ACCENT_BLUE;
            case HIGH   -> WARNING;
            case URGENT -> DANGER;
        };
    }

    public static Color statusColor(tracker.model.Assignment.Status s) {
        return switch(s) {
            case PENDING     -> TEXT_SECONDARY;
            case IN_PROGRESS -> ACCENT_BLUE;
            case COMPLETED   -> SUCCESS;
            case OVERDUE     -> DANGER;
        };
    }
}
