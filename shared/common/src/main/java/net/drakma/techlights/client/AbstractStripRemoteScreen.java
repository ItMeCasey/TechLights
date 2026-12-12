package net.drakma.techlights.client;

import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.platform.PlatformBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;

/**
 * Shared layout, rendering, and input logic for the Modern RGBA LED Strip Remote GUI.
 */
public final class AbstractStripRemoteScreen {
    public static final int PANEL_W = 248;
    public static final int PANEL_H = 266;

    private static final int BG_OUTER = 0xEE0F1018;
    private static final int BG_CARD = 0xFF171926;
    private static final int BORDER_ACCENT = 0xFF2EC4D6;
    private static final int BORDER_MUTED = 0xFF2E3248;
    private static final int TEXT_PRIMARY = 0xFFF4F2FF;
    private static final int TEXT_MUTED = 0xFFA9A4C8;
    private static final int PILL_OFF = 0xFF232638;

    private final BlockPos targetPos;
    private boolean powerOn;
    private int colorOrdinal;
    private int alarmColor2Ordinal;
    private int effectOrdinal;
    private int brightness;
    private boolean reverseDir;
    private boolean applyToConnected = true;

    public interface Painter {
        void fill(int x1, int y1, int x2, int y2, int argb);

        void drawText(Font font, String text, int x, int y, int argb, boolean shadow);
    }

    public AbstractStripRemoteScreen(BlockPos targetPos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        this.targetPos = targetPos;
        this.powerOn = powerOn;
        this.colorOrdinal = colorOrdinal;
        this.alarmColor2Ordinal = alarmColor2Ordinal;
        this.effectOrdinal = effectOrdinal;
        this.brightness = Math.max(1, Math.min(15, brightness));
        this.reverseDir = reverseDir;
    }

    public void render(Painter p, Font font, int screenW, int screenH, int mouseX, int mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        // Outer glass-slate frame + cyan accent top bar
        p.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, BORDER_MUTED);
        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG_OUTER);
        p.fill(left, top, left + PANEL_W, top + 2, BORDER_ACCENT);

        // Header
        p.drawText(font, "LED STRIP REMOTE", left + 12, top + 10, TEXT_PRIMARY, true);
        p.drawText(font, targetPos.getX() + ", " + targetPos.getY() + ", " + targetPos.getZ(), left + 12, top + 21, TEXT_MUTED, false);

        // Power Pill (top right)
        int pwrX = left + PANEL_W - 64;
        int pwrY = top + 10;
        p.fill(pwrX, pwrY, pwrX + 52, pwrY + 18, powerOn ? 0xFF1F9D6B : 0xFF9E2F3B);
        p.drawText(font, powerOn ? "ON" : "OFF", pwrX + (powerOn ? 19 : 16), pwrY + 5, TEXT_PRIMARY, true);

        // Connected Run toggle pill
        int runX = left + 12;
        int runY = top + 36;
        p.fill(runX, runY, runX + PANEL_W - 24, runY + 18, applyToConnected ? 0xFF1B4454 : PILL_OFF);
        p.fill(runX, runY, runX + 3, runY + 18, applyToConnected ? BORDER_ACCENT : BORDER_MUTED);
        String runLabel = applyToConnected ? "Target: Connected Strip Run" : "Target: Single Strip Only";
        p.drawText(font, runLabel, runX + 10, runY + 5, TEXT_PRIMARY, false);

        // Color Swatches (13 colors: 7 on row 1, 6 on row 2)
        p.drawText(font, "COLOR", left + 12, top + 62, TEXT_MUTED, false);
        TechLightColor[] colors = TechLightColor.values();
        for (int i = 0; i < colors.length; i++) {
            int col = i % 7;
            int row = i / 7;
            int sx = left + 12 + col * 32;
            int sy = top + 74 + row * 24;
            int rgb = 0xFF000000 | (colors[i].r() << 16) | (colors[i].g() << 8) | colors[i].b();
            boolean selected = (i == colorOrdinal);
            if (selected) {
                p.fill(sx - 2, sy - 2, sx + 28, sy + 20, BORDER_ACCENT);
            } else {
                p.fill(sx - 1, sy - 1, sx + 27, sy + 19, BORDER_MUTED);
            }
            p.fill(sx, sy, sx + 26, sy + 18, rgb);
        }

        // Alarm 2nd Color Swatches (13 compact swatches in 1 row)
        p.drawText(font, "ALARM 2ND COLOR", left + 12, top + 125, TEXT_MUTED, false);
        for (int i = 0; i < colors.length; i++) {
            int sx = left + 12 + i * 17;
            int sy = top + 136;
            int rgb = 0xFF000000 | (colors[i].r() << 16) | (colors[i].g() << 8) | colors[i].b();
            boolean selected = (i == alarmColor2Ordinal);
            if (selected) {
                p.fill(sx - 2, sy - 2, sx + 16, sy + 13, BORDER_ACCENT);
            } else {
                p.fill(sx - 1, sy - 1, sx + 15, sy + 12, BORDER_MUTED);
            }
            p.fill(sx, sy, sx + 14, sy + 11, rgb);
        }

        // Effects (6 pills: 3x2 grid)
        p.drawText(font, "EFFECT", left + 12, top + 156, TEXT_MUTED, false);
        LedEffectProperty[] effects = LedEffectProperty.values();
        for (int i = 0; i < effects.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int ex = left + 12 + col * 76;
            int ey = top + 168 + row * 22;
            boolean selected = (i == effectOrdinal);
            p.fill(ex, ey, ex + 72, ey + 18, selected ? 0xFF1B4454 : PILL_OFF);
            if (selected) {
                p.fill(ex, ey + 16, ex + 72, ey + 18, BORDER_ACCENT);
            }
            p.drawText(font, effects[i].displayName(), ex + 6, ey + 5, TEXT_PRIMARY, false);
        }

        // Motion Direction Pill
        int dirX = left + 12;
        int dirY = top + 214;
        p.fill(dirX, dirY, dirX + PANEL_W - 24, dirY + 16, reverseDir ? 0xFF2D2246 : PILL_OFF);
        p.fill(dirX, dirY, dirX + 3, dirY + 16, BORDER_ACCENT);
        String dirLabel = reverseDir ? "Direction: << Reverse" : "Direction: >> Forward";
        p.drawText(font, dirLabel, dirX + 10, dirY + 4, TEXT_PRIMARY, false);

        // Brightness Slider (1..15)
        p.drawText(font, "BRIGHTNESS: " + brightness, left + 12, top + 236, TEXT_MUTED, false);
        int slX = left + 12;
        int slY = top + 248;
        int slW = PANEL_W - 24;
        p.fill(slX, slY + 3, slX + slW, slY + 9, PILL_OFF);
        int fillW = Math.round(((brightness - 1) / 14.0f) * slW);
        p.fill(slX, slY + 3, slX + fillW, slY + 9, BORDER_ACCENT);
        int knobX = slX + fillW - 3;
        p.fill(knobX, slY, knobX + 6, slY + 12, TEXT_PRIMARY);
    }

    public boolean mouseClicked(int screenW, int screenH, double mouseX, double mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        // Power Pill
        int pwrX = left + PANEL_W - 64;
        int pwrY = top + 10;
        if (hit(mouseX, mouseY, pwrX, pwrY, 52, 18)) {
            powerOn = !powerOn;
            sendUpdate();
            return true;
        }

        // Connected Run Pill
        int runX = left + 12;
        int runY = top + 36;
        if (hit(mouseX, mouseY, runX, runY, PANEL_W - 24, 18)) {
            applyToConnected = !applyToConnected;
            return true;
        }

        // Color Swatches
        TechLightColor[] colors = TechLightColor.values();
        for (int i = 0; i < colors.length; i++) {
            int col = i % 7;
            int row = i / 7;
            int sx = left + 12 + col * 32;
            int sy = top + 74 + row * 24;
            if (hit(mouseX, mouseY, sx, sy, 26, 18)) {
                colorOrdinal = i;
                sendUpdate();
                return true;
            }
        }

        // Alarm 2nd Color Swatches
        for (int i = 0; i < colors.length; i++) {
            int sx = left + 12 + i * 17;
            int sy = top + 136;
            if (hit(mouseX, mouseY, sx, sy, 14, 11)) {
                alarmColor2Ordinal = i;
                sendUpdate();
                return true;
            }
        }

        // Effect Pills
        LedEffectProperty[] effects = LedEffectProperty.values();
        for (int i = 0; i < effects.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int ex = left + 12 + col * 76;
            int ey = top + 168 + row * 22;
            if (hit(mouseX, mouseY, ex, ey, 72, 18)) {
                effectOrdinal = i;
                sendUpdate();
                return true;
            }
        }

        // Direction Pill
        if (hit(mouseX, mouseY, left + 12, top + 214, PANEL_W - 24, 16)) {
            reverseDir = !reverseDir;
            sendUpdate();
            return true;
        }

        // Brightness Slider
        return handleBrightnessDrag(screenW, screenH, mouseX, mouseY);
    }

    public boolean handleBrightnessDrag(int screenW, int screenH, double mouseX, double mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        int slX = left + 12;
        int slY = top + 243;
        int slW = PANEL_W - 24;
        if (hit(mouseX, mouseY, slX - 4, slY, slW + 8, 22)) {
            double ratio = Math.max(0.0, Math.min(1.0, (mouseX - slX) / slW));
            int nextLum = 1 + (int) Math.round(ratio * 14.0);
            if (nextLum != brightness) {
                brightness = nextLum;
                sendUpdate();
            }
            return true;
        }
        return false;
    }

    private void sendUpdate() {
        PlatformBridge.get().sendStripControl(new StripControlData(
                targetPos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir, applyToConnected
        ));
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
