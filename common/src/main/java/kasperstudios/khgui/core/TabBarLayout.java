package kasperstudios.khgui.core;

import net.minecraft.client.gui.Font;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntPredicate;

/**
 * Single source of truth for tab-bar geometry.
 *
 * Both rendering and hit-testing MUST go through this class. Previously each
 * call site recomputed widths on its own, so the close "x" hitbox and the
 * painted icon drifted apart as soon as a tab got a dirty marker or the bar
 * overflowed horizontally.
 */
public final class TabBarLayout {

    /** Gap between two neighbouring tabs. */
    public static final int TAB_GAP = 2;
    /** Never render a tab narrower than this — keeps the close button usable. */
    public static final int MIN_TAB_WIDTH = 64;
    /** Tab wider than this gets its label truncated with an ellipsis. */
    public static final int MAX_TAB_WIDTH = 200;
    /** Left padding between the tab edge and the label. */
    public static final int TEXT_LEFT_PADDING = 10;
    /** Right padding between the close icon and the tab edge. */
    public static final int TEXT_RIGHT_PADDING = 8;
    /** Size of the painted close glyph. */
    public static final int CLOSE_ICON_SIZE = 12;
    /** Size of the close button hitbox (larger than the glyph, easier to click). */
    public static final int CLOSE_HITBOX_SIZE = 16;
    /** Marker prepended to a tab that has unsaved changes. */
    public static final String DIRTY_MARKER = "\u2022 ";

    private TabBarLayout() {
    }

    /** Immutable geometry of one rendered tab. */
    public static final class TabRect {
        public final int index;
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final String name;
        public final boolean dirty;

        TabRect(int index, int x, int y, int width, int height, String name, boolean dirty) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.name = name;
            this.dirty = dirty;
        }

        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }

        /** Label actually painted on the tab (dirty marker included). */
        public String label() {
            return dirty ? DIRTY_MARKER + name : name;
        }

        /** Left edge of the painted close glyph. */
        public int closeX() {
            return right() - TEXT_RIGHT_PADDING - CLOSE_ICON_SIZE;
        }

        /** Vertical offset of the close glyph, centred inside the tab. */
        public int closeY(Font font) {
            return y + (height - CLOSE_ICON_SIZE) / 2;
        }

        /** Hitbox of the close button; never overlaps the label area. */
        public int closeHitX() {
            return right() - CLOSE_HITBOX_SIZE - (TEXT_RIGHT_PADDING - (CLOSE_HITBOX_SIZE - CLOSE_ICON_SIZE) / 2);
        }

        public int closeHitY(Font font) {
            return y + (height - CLOSE_HITBOX_SIZE) / 2;
        }

        public boolean isCloseHit(double mx, double my, Font font) {
            int cx = closeHitX();
            int cy = closeHitY(font);
            return mx >= cx && mx < cx + CLOSE_HITBOX_SIZE
                    && my >= cy && my < cy + CLOSE_HITBOX_SIZE;
        }

        public boolean contains(double mx, double my) {
            return mx >= x && mx < right() && my >= y && my < bottom();
        }

        /** Horizontal room available for the label before it would collide with the close button. */
        public int textSpace() {
            int left = x + TEXT_LEFT_PADDING;
            int right = closeX() - 4;
            return Math.max(0, right - left);
        }
    }

    /**
     * Computes the full tab strip.
     *
     * @param font      font used for measuring
     * @param tabs      tab labels (file names)
     * @param dirty     predicate telling whether tab {@code i} has unsaved changes
     * @param startX    left edge of the strip, already offset by scrolling
     * @param y         top edge of the strip
     * @param height    strip height
     * @param available max horizontal room the strip may occupy
     * @return one entry per tab, in render order
     */
    public static List<TabRect> compute(Font font, List<String> tabs, IntPredicate dirty,
                                        int startX, int y, int height, int available) {
        if (tabs == null || tabs.isEmpty() || available <= 0) {
            return Collections.emptyList();
        }

        int count = tabs.size();
        int[] widths = new int[count];
        int total = 0;

        for (int i = 0; i < count; i++) {
            String name = tabs.get(i) != null ? tabs.get(i) : "";
            boolean isDirty = dirty != null && dirty.test(i);
            String label = isDirty ? DIRTY_MARKER + name : name;

            // Width is derived from the label that is actually painted — including
            // the dirty marker — otherwise the marker pushes the text into the
            // close button of narrow tabs.
            int labelWidth = font.width(label);
            int natural = labelWidth + TEXT_LEFT_PADDING + TEXT_RIGHT_PADDING + CLOSE_ICON_SIZE + 4;
            widths[i] = Math.max(MIN_TAB_WIDTH, Math.min(MAX_TAB_WIDTH, natural));
            total += widths[i];
        }

        total += TAB_GAP * Math.max(0, count - 1);

        // When the strip does not fit, shrink tabs proportionally down to the
        // minimum width instead of letting them pile up under the toolbar.
        if (total > available && count > 0) {
            int gaps = TAB_GAP * Math.max(0, count - 1);
            int budget = Math.max(0, available - gaps);
            int minTotal = MIN_TAB_WIDTH * count;

            if (budget <= minTotal) {
                for (int i = 0; i < count; i++) {
                    widths[i] = MIN_TAB_WIDTH;
                }
            } else {
                int excess = total - gaps - budget;
                int shrinkable = 0;
                for (int i = 0; i < count; i++) {
                    shrinkable += widths[i] - MIN_TAB_WIDTH;
                }
                for (int i = 0; i < count && shrinkable > 0; i++) {
                    int take = Math.min(widths[i] - MIN_TAB_WIDTH,
                            Math.max(1, (widths[i] - MIN_TAB_WIDTH) * excess / shrinkable));
                    widths[i] -= take;
                }
            }
        }

        List<TabRect> result = new ArrayList<>(count);
        int cursor = startX;
        for (int i = 0; i < count; i++) {
            String name = tabs.get(i) != null ? tabs.get(i) : "";
            boolean isDirty = dirty != null && dirty.test(i);
            result.add(new TabRect(i, cursor, y, widths[i], height, name, isDirty));
            cursor += widths[i] + TAB_GAP;
        }
        return result;
    }

    /** Total width the strip needs for the given tabs, honouring the minimum width. */
    public static int totalWidth(Font font, List<String> tabs, IntPredicate dirty) {
        if (tabs == null || tabs.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < tabs.size(); i++) {
            String name = tabs.get(i) != null ? tabs.get(i) : "";
            boolean isDirty = dirty != null && dirty.test(i);
            String label = isDirty ? DIRTY_MARKER + name : name;
            int natural = font.width(label) + TEXT_LEFT_PADDING + TEXT_RIGHT_PADDING + CLOSE_ICON_SIZE + 4;
            total += Math.max(MIN_TAB_WIDTH, Math.min(MAX_TAB_WIDTH, natural));
        }
        return total + TAB_GAP * Math.max(0, tabs.size() - 1);
    }

    /** Largest valid scroll offset for the strip. */
    public static int maxScroll(Font font, List<String> tabs, IntPredicate dirty, int available) {
        if (tabs == null || tabs.isEmpty() || available <= 0) {
            return 0;
        }
        // Measure the strip the way it is actually laid out (shrunk when it barely
        // overflows, left at MIN_TAB_WIDTH when it does not fit at all) — using the
        // natural width here would report scroll room that does not exist.
        List<TabRect> rects = compute(font, tabs, dirty, 0, 0, 0, available);
        if (rects.isEmpty()) {
            return 0;
        }
        return Math.max(0, rects.get(rects.size() - 1).right() - available);
    }

    /** Truncates a label so it fits {@code space} pixels, appending an ellipsis. */
    public static String ellipsize(Font font, String label, int space) {
        if (label == null || label.isEmpty() || space <= 0) {
            return "";
        }
        if (font.width(label) <= space) {
            return label;
        }
        String ellipsis = "...";
        int ellipsisWidth = font.width(ellipsis);
        if (space <= ellipsisWidth) {
            return font.plainSubstrByWidth(label, space);
        }
        return font.plainSubstrByWidth(label, space - ellipsisWidth) + ellipsis;
    }
}
