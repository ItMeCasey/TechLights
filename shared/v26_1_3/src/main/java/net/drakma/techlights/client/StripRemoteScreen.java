package net.drakma.techlights.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class StripRemoteScreen extends AbstractV26StripRemoteScreen {
    public StripRemoteScreen(BlockPos targetPos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        super(targetPos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderRemote(graphics, mouseX, mouseY);
    }
}
