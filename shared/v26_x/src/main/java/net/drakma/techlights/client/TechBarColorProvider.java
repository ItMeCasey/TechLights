package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Set;

/**
 * MC 26.x BlockTintSource provider for LED Light Bar Alarm mode (Color 1 + Color 2).
 */
public final class TechBarColorProvider {
    private TechBarColorProvider() {
    }

    public static List<BlockTintSource> createSources() {
        BlockTintSource tint0 = new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                if (state.hasProperty(AbstractTechBarBlock.COLOR)) {
                    TechLightColor c = state.getValue(AbstractTechBarBlock.COLOR).toCore();
                    return 0xFF000000 | (c.r() << 16) | (c.g() << 8) | c.b();
                }
                return 0xFFFFFFFF;
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(AbstractTechBarBlock.COLOR);
            }
        };

        BlockTintSource tint1 = new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return 0xFFF5A820;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                if (level != null && pos != null && level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity be) {
                    TechLightColor[] colors = TechLightColor.values();
                    int idx = Math.max(0, Math.min(colors.length - 1, be.getAlarmColor2Ordinal()));
                    TechLightColor c = colors[idx];
                    return 0xFF000000 | (c.r() << 16) | (c.g() << 8) | c.b();
                }
                return 0xFFF5A820;
            }
        };

        return List.of(tint0, tint1);
    }
}
