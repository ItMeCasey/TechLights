package net.drakma.techlights.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Shared 26.x base for the Modern RGBA LED Strip Remote GUI.
 */
public abstract class AbstractV26StripRemoteScreen extends Screen {
    protected final AbstractStripRemoteScreen logic;

    protected AbstractV26StripRemoteScreen(BlockPos targetPos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        super(Component.literal("LED Strip Remote"));
        this.logic = new AbstractStripRemoteScreen(targetPos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir);
    }

    protected void renderRemote(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        logic.render(new AbstractStripRemoteScreen.Painter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                graphics.fill(x1, y1, x2, y2, argb);
            }

            @Override
            public void drawText(Font f, String text, int x, int y, int argb, boolean shadow) {
                graphics.text(f, text, x, y, argb, shadow);
            }
        }, font, width, height, mouseX, mouseY);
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
        if (MouseUi.uiButton(event.button()) == 0 && logic.handleBrightnessDrag(width, height, event.x(), event.y())) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
