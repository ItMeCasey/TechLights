package net.drakma.techlights.client;

import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.platform.PlatformBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;

/**
 * Shared layout, rendering, and input logic for the Beacon Settings GUI (1-4 beams + speed).
 */
public final class AbstractBeaconSettingsScreen {
    public static final int PANEL_W = 220;
    public static final int PANEL_H = 132;

    private static final int BG_OUTER = 0xEE0F1018;
    private static final int BORDER_ACCENT = 0xFF2EC4D6;
    private static final int BORDER_MUTED = 0xFF2E3248;
    private static final int TEXT_PRIMARY = 0xFFF4F2FF;
    private static final int TEXT_MUTED = 0xFFA9A4C8;
    private static final int PILL_OFF = 0xFF232638;

    private final BlockPos targetPos;
    private int beamCount;
    private int speed;

    public AbstractBeaconSettingsScreen(BlockPos targetPos, int beamCount, int speed) {
        this.targetPos = targetPos;
        this.beamCount = Math.max(1, Math.min(4, beamCount));
        this.speed = Math.max(1, Math.min(10, speed));
    }

    public void render(AbstractStripRemoteScreen.Painter p, Font font, int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        p.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, BORDER_MUTED);
        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG_OUTER);
        p.fill(left, top, left + PANEL_W, top + 2, BORDER_ACCENT);

        p.drawText(font, "BEACON SETTINGS", left + 12, top + 10, TEXT_PRIMARY, true);
        p.drawText(font, targetPos.getX() + ", " + targetPos.getY() + ", " + targetPos.getZ(), left + 12, top + 21, TEXT_MUTED, false);

        // Beam count 1..4
        p.drawText(font, "BEAMS (EMITTERS)", left + 12, top + 40, TEXT_MUTED, false);
        for (int b = 1; b <= 4; b++) {
            int bx = left + 12 + (b - 1) * 50;
            int by = top + 52;
            boolean selected = (b == beamCount);
            p.fill(bx, by, bx + 46, by + 20, selected ? 0xFF1B4454 : PILL_OFF);
            if (selected) {
                p.fill(bx, by + 18, bx + 46, by + 20, BORDER_ACCENT);
            }
            p.drawText(font, Integer.toString(b), bx + 20, by + 6, TEXT_PRIMARY, true);
        }

        // Speed slider 1..10
        p.drawText(font, "ROTATION SPEED: " + speed, left + 12, top + 86, TEXT_MUTED, false);
        int slX = left + 12;
        int slY = top + 100;
        int slW = PANEL_W - 24;
        p.fill(slX, slY + 3, slX + slW, slY + 9, PILL_OFF);
        int fillW = Math.round(((speed - 1) / 9.0f) * slW);
        p.fill(slX, slY + 3, slX + fillW, slY + 9, BORDER_ACCENT);
        int knobX = slX + fillW - 3;
        p.fill(knobX, slY, knobX + 6, slY + 12, TEXT_PRIMARY);
    }

    public boolean mouseClicked(int screenW, int screenH, double mouseX, double mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        for (int b = 1; b <= 4; b++) {
            int bx = left + 12 + (b - 1) * 50;
            int by = top + 52;
            if (hit(mouseX, mouseY, bx, by, 46, 20)) {
                beamCount = b;
                sendUpdate();
                return true;
            }
        }
        return handleSpeedDrag(screenW, screenH, mouseX, mouseY);
    }

    public boolean handleSpeedDrag(int screenW, int screenH, double mouseX, double mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        int slX = left + 12;
        int slY = top + 95;
        int slW = PANEL_W - 24;
        if (hit(mouseX, mouseY, slX - 4, slY, slW + 8, 22)) {
            double ratio = Math.max(0.0, Math.min(1.0, (mouseX - slX) / slW));
            int nextSpeed = 1 + (int) Math.round(ratio * 9.0);
            if (nextSpeed != speed) {
                speed = nextSpeed;
                sendUpdate();
            }
            return true;
        }
        return false;
    }

    private void sendUpdate() {
        PlatformBridge.get().sendBeaconControl(new BeaconControlData(targetPos, beamCount, speed));
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
