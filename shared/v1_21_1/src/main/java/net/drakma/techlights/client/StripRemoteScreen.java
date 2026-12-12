package net.drakma.techlights.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * MC 1.21.1 Modern RGBA LED Strip Remote GUI.
 */
public class StripRemoteScreen extends Screen {
    private final AbstractStripRemoteScreen logic;

    public StripRemoteScreen(BlockPos targetPos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        super(Component.literal("LED Strip Remote"));
        this.logic = new AbstractStripRemoteScreen(targetPos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        logic.render(new AbstractStripRemoteScreen.Painter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                graphics.fill(x1, y1, x2, y2, argb);
            }

            @Override
            public void drawText(Font f, String text, int x, int y, int argb, boolean shadow) {
                graphics.drawString(f, text, x, y, argb, shadow);
            }
        }, font, width, height, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && logic.mouseClicked(width, height, mouseX, mouseY)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && logic.handleBrightnessDrag(width, height, mouseX, mouseY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
