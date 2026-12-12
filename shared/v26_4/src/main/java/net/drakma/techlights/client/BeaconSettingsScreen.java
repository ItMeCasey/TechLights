package net.drakma.techlights.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class BeaconSettingsScreen extends AbstractV26BeaconSettingsScreen {
    public BeaconSettingsScreen(BlockPos targetPos, int beamCount, int speed) {
        super(targetPos, beamCount, speed);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderBeacon(graphics);
    }
}
