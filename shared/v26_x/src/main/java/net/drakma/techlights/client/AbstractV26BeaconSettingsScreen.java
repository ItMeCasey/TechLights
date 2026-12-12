package net.drakma.techlights.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Shared 26.x base for the Beacon Settings GUI.
 */
public abstract class AbstractV26BeaconSettingsScreen extends Screen {
    protected final AbstractBeaconSettingsScreen logic;

    protected AbstractV26BeaconSettingsScreen(BlockPos targetPos, int beamCount, int speed) {
        super(Component.literal("Beacon Settings"));
        this.logic = new AbstractBeaconSettingsScreen(targetPos, beamCount, speed);
    }

    protected void renderBeacon(GuiGraphicsExtractor graphics) {
        logic.render(new AbstractStripRemoteScreen.Painter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                graphics.fill(x1, y1, x2, y2, argb);
            }

            @Override
            public void drawText(Font f, String text, int x, int y, int argb, boolean shadow) {
                graphics.text(f, text, x, y, argb, shadow);
            }
        }, font, width, height);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (MouseUi.uiButton(event.button()) == 0 && logic.mouseClicked(width, height, event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (MouseUi.uiButton(event.button()) == 0 && logic.handleSpeedDrag(width, height, event.x(), event.y())) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
