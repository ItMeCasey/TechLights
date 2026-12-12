package net.drakma.techlights.platform;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * VersionBridge for Minecraft 26.1.2 - 26.3.
 */
public final class V26_xVersionBridge extends AbstractV26VersionBridge {

    @Override
    public FluidState getWaterSourceState() {
        return Fluids.WATER.getSource(false);
    }
}
