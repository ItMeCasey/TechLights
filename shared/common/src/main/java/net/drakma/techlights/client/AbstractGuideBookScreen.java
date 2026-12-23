package net.drakma.techlights.client;

import net.minecraft.client.gui.Font;

/**
 * Shared layout, rendering, and pagination logic for the Tech Lights Guide Book GUI.
 */
public final class AbstractGuideBookScreen {
    public static final int PANEL_W = 300;
    public static final int PANEL_H = 216;

    private static final int BG_OUTER = 0xEE0F1018;
    private static final int BG_CARD = 0xFF171926;
    private static final int BORDER_ACCENT = 0xFF2EC4D6;
    private static final int BORDER_MUTED = 0xFF2E3248;
    private static final int TEXT_PRIMARY = 0xFFF4F2FF;
    private static final int TEXT_MUTED = 0xFFA9A4C8;
    private static final int PILL_OFF = 0xFF232638;

    private static final String[] TITLES = {
            "Overview",
            "Light Styles",
            "Screwdriver & Switches",
            "LED Bars & Remote",
            "Shaders & Config"
    };

    private static final String[][] PAGES = {
            {
                    "Welcome to Tech Lights!",
                    "Craftable, customizable colored lighting in 13 colors",
                    "and 8 architectural styles.",
                    "- Right-Click any light to toggle it ON or OFF.",
                    "- Rotate key (R) turns a light before you place it.",
                    "- Directional placement: attaches to floors, walls,",
                    "  and ceilings. Supports waterlogging & redstone.",
                    "- Shift + Right-Click with Screwdriver to dim (1-15).",
                    "- Re-color any fixture in a crafting grid with dye."
            },
            {
                    "8 Architectural Light Styles:",
                    "- Compact Tech Light: sleek low-profile puck fixture.",
                    "- LED Light Bar: seamless connected strip with 6 effects.",
                    "- Industrial Bulkhead: caged circular wall/ceiling light.",
                    "- Ceiling Panel: full-block recessed studio panel.",
                    "- Pendant Fixture: suspended hanging bar light.",
                    "- Floodlight: directional high-output spot fixture.",
                    "- Corner Strip: angled cove/edge trim light.",
                    "- Hazard Beacon: rotating 1-4 beam emitter."
            },
            {
                    "Screwdriver & Wireless Switches:",
                    "- Shift + Right-Click air with Screwdriver to switch",
                    "  between Connect and Disconnect modes.",
                    "- Right-Click a Switch, then lights, to link them.",
                    "- Rotate key (R) turns the placed light you look at.",
                    "- Dimming: Shift + Right-Click a light or Switch",
                    "  to cycle luminance (1-15) across linked lights.",
                    "- Beacons: Ctrl + Right-Click a Hazard Beacon with",
                    "  the Screwdriver to set Beams (1-4) & Speed (1-10)."
            },
            {
                    "LED Light Bars & Strip Remote:",
                    "- Place LED Light Bars side-by-side for seamless",
                    "  connected runs without end-caps between segments.",
                    "- Shift + Right-Click a Bar (empty hand) to cycle",
                    "  effects: Solid, Strobe, Pulse, Rainbow, Chase, Alarm.",
                    "- Right-Click a Bar with the Strip Remote to pair",
                    "  and open the RGBA Remote GUI (re-open in air!).",
                    "- Pick Color 1, Alarm 2nd Color, Effect, Direction",
                    "  (Forward/Reverse), Brightness, and Connected Run."
            },
            {
                    "Shaders, Colored Lighting & Config:",
                    "- Built-in LabPBR *_s.png maps for Iris, Oculus,",
                    "  Complementary Reimagined/Unbound, & Shimmer.",
                    "- Without an external shader pack, Tech Lights casts",
                    "  built-in surface-projected colored light.",
                    "- Customize radius, intensity, falloff, and switch",
                    "  range in config/techlights.json.",
                    "- Run /techlights reload in-game to apply config",
                    "  edits immediately without restarting."
            }
    };

    private int page = 0;

    public void render(AbstractStripRemoteScreen.Painter p, Font font, int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        p.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, BORDER_MUTED);
        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG_OUTER);
        p.fill(left, top, left + PANEL_W, top + 2, BORDER_ACCENT);

        p.drawText(font, "TECH LIGHTS GUIDE", left + 12, top + 10, TEXT_PRIMARY, true);
        String pageCounter = "Page " + (page + 1) + " / " + PAGES.length;
        p.drawText(font, pageCounter, left + PANEL_W - 64, top + 10, TEXT_MUTED, false);

        // Chapter tabs (5 tabs)
        int tabW = (PANEL_W - 24 - 16) / 5;
        for (int i = 0; i < TITLES.length; i++) {
            int tx = left + 12 + i * (tabW + 4);
            int ty = top + 26;
            boolean active = (i == page);
            p.fill(tx, ty, tx + tabW, ty + 16, active ? 0xFF1B4454 : PILL_OFF);
            if (active) {
                p.fill(tx, ty + 14, tx + tabW, ty + 16, BORDER_ACCENT);
            }
            String shortTitle = switch (i) {
                case 0 -> "Intro";
                case 1 -> "Styles";
                case 2 -> "Switch";
                case 3 -> "Bars";
                default -> "Shader";
            };
            p.drawText(font, shortTitle, tx + 6, ty + 4, active ? TEXT_PRIMARY : TEXT_MUTED, false);
        }

        // Content card
        int cardX = left + 12;
        int cardY = top + 48;
        int cardW = PANEL_W - 24;
        int cardH = PANEL_H - 86;
        p.fill(cardX, cardY, cardX + cardW, cardY + cardH, BG_CARD);
        p.drawText(font, TITLES[page], cardX + 10, cardY + 8, BORDER_ACCENT, true);

        String[] lines = PAGES[page];
        for (int i = 0; i < lines.length; i++) {
            p.drawText(font, lines[i], cardX + 10, cardY + 24 + i * 11, TEXT_PRIMARY, false);
        }

        // Prev / Next buttons
        int btnY = top + PANEL_H - 28;
        p.fill(left + 12, btnY, left + 76, btnY + 18, page > 0 ? 0xFF1B4454 : PILL_OFF);
        p.drawText(font, "< Prev", left + 26, btnY + 5, page > 0 ? TEXT_PRIMARY : TEXT_MUTED, false);

        p.fill(left + PANEL_W - 76, btnY, left + PANEL_W - 12, btnY + 18, page < PAGES.length - 1 ? 0xFF1B4454 : PILL_OFF);
        p.drawText(font, "Next >", left + PANEL_W - 60, btnY + 5, page < PAGES.length - 1 ? TEXT_PRIMARY : TEXT_MUTED, false);
    }

    public boolean mouseClicked(int screenW, int screenH, double mouseX, double mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        int tabW = (PANEL_W - 24 - 16) / 5;
        for (int i = 0; i < TITLES.length; i++) {
            int tx = left + 12 + i * (tabW + 4);
            int ty = top + 26;
            if (hit(mouseX, mouseY, tx, ty, tabW, 16)) {
                page = i;
                return true;
            }
        }

        int btnY = top + PANEL_H - 28;
        if (page > 0 && hit(mouseX, mouseY, left + 12, btnY, 64, 18)) {
            page--;
            return true;
        }
        if (page < PAGES.length - 1 && hit(mouseX, mouseY, left + PANEL_W - 76, btnY, 64, 18)) {
            page++;
            return true;
        }
        return false;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
