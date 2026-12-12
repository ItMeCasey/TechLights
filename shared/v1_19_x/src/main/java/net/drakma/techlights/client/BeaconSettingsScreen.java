package net.drakma.techlights.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * MC 1.19.2 / 1.19.4 Beacon Settings GUI.
 */
public class BeaconSettingsScreen extends Screen {
    private final AbstractBeaconSettingsScreen logic;

    public BeaconSettingsScreen(BlockPos targetPos, int beamCount, int speed) {
        super(Component.literal("Beacon Settings"));
        this.logic = new AbstractBeaconSettingsScreen(targetPos, beamCount, speed);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.render(poseStack, mouseX, mouseY, partialTick);
        logic.render(new AbstractStripRemoteScreen.Painter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                GuiComponent.fill(poseStack, x1, y1, x2, y2, argb);
            }

            @Override
            public void drawText(Font f, String text, int x, int y, int argb, boolean shadow) {
                if (shadow) {
                    f.drawShadow(poseStack, text, x, y, argb);
                } else {
                    f.draw(poseStack, text, x, y, argb);
                }
            }
        }, font, width, height);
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
        if (button == 0 && logic.handleSpeedDrag(width, height, mouseX, mouseY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
