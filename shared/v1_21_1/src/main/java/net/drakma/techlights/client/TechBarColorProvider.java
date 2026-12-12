package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MC 1.21.1 BlockColor tint provider for LED Light Bar Alarm mode (Color 1 + Color 2).
 */
public final class TechBarColorProvider {
    private TechBarColorProvider() {
    }

    public static int getColor(BlockState state, BlockAndTintGetter level, BlockPos pos, int tintIndex) {
        if (tintIndex == 0 && state.hasProperty(AbstractTechBarBlock.COLOR)) {
            TechLightColor c = state.getValue(AbstractTechBarBlock.COLOR).toCore();
            return 0xFF000000 | (c.r() << 16) | (c.g() << 8) | c.b();
        }
        if (tintIndex == 1 && level != null && pos != null) {
            if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity be) {
                TechLightColor[] colors = TechLightColor.values();
                int idx = Math.max(0, Math.min(colors.length - 1, be.getAlarmColor2Ordinal()));
                TechLightColor c = colors[idx];
                return 0xFF000000 | (c.r() << 16) | (c.g() << 8) | c.b();
            }
            return 0xFFF5A820;
        }
        return -1;
    }
}
