package net.drakma.techlights.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class StripRemoteScreen extends AbstractV26StripRemoteScreen {
    public StripRemoteScreen(BlockPos targetPos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        super(targetPos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderRemote(graphics, 0, 0);
    }
}
