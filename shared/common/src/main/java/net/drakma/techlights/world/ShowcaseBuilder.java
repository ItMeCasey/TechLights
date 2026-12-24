package net.drakma.techlights.world;

import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.block.TechLightColorProperty;
import net.drakma.techlights.block.TechLightDirection;
import net.drakma.techlights.block.entity.AbstractSwitchBlockEntity;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * Builds an enclosed dark deepslate showcase gallery displaying all 8 light styles × 13 colors,
 * all 6 LED strip effects, a brightness ramp (1-15), and a pre-linked switch demo.
 */
public final class ShowcaseBuilder {
    private ShowcaseBuilder() {
    }

    public static void buildGallery(ServerLevel level, BlockPos origin) {
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        int width = 34;
        int length = 30;
        int height = 7;

        BlockState floor = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState wall = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState ceiling = Blocks.POLISHED_DEEPSLATE.defaultBlockState();

        // 1. Clear interior and build dark enclosed hall
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < length; dz++) {
                level.setBlock(new BlockPos(ox + dx, oy, oz + dz), floor, 3);
                level.setBlock(new BlockPos(ox + dx, oy + height, oz + dz), ceiling, 3);
                for (int dy = 1; dy < height; dy++) {
                    boolean border = dx == 0 || dx == width - 1 || dz == 0 || dz == length - 1;
                    level.setBlock(new BlockPos(ox + dx, oy + dy, oz + dz), border ? wall : Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // 2. Display all 8 styles × 13 colors on 4 double-sided deepslate display walls
        TechLightStyle[] styles = TechLightStyle.values();
        TechLightColor[] colors = TechLightColor.values();
        for (int s = 0; s < styles.length; s++) {
            TechLightStyle style = styles[s];
            int rowPair = s / 2;
            boolean southSide = (s % 2) == 0;
            int wallZ = oz + 4 + rowPair * 5;
            TechLightDirection mountDir = southSide ? TechLightDirection.NORTH : TechLightDirection.SOUTH;
            int lightZ = southSide ? wallZ - 1 : wallZ + 1;

            for (int c = 0; c < colors.length; c++) {
                int x = ox + 4 + c * 2;
                // Deepslate backing pillar
                for (int dy = 1; dy <= 4; dy++) {
                    level.setBlock(new BlockPos(x, oy + dy, wallZ), wall, 3);
                }

                Block block = style == TechLightStyle.BAR
                        ? TechLightsRegistries.TECH_BAR.get()
                        : TechLightsRegistries.getLightBlock(style, colors[c]);
                BlockState state = block.defaultBlockState()
                        .setValue(AbstractTechLightBlock.ON, true)
                        .setValue(AbstractTechLightBlock.MAX_LUM, 15)
                        .setValue(AbstractTechLightBlock.DIRECTION, style == TechLightStyle.PENDANT ? TechLightDirection.DOWN : mountDir);
                if (style == TechLightStyle.BAR) {
                    state = state.setValue(AbstractTechBarBlock.COLOR, TechLightColorProperty.fromCore(colors[c]));
                }

                BlockPos placePos = style == TechLightStyle.PENDANT
                        ? new BlockPos(x, oy + height - 1, lightZ)
                        : new BlockPos(x, oy + 2, lightZ);
                level.setBlock(placePos, state, 3);
            }
        }

        // 3. LED Light Bar Effects showcase along the east wall (all 6 effects active)
        LedEffectProperty[] effects = LedEffectProperty.values();
        int effWallX = ox + width - 2;
        for (int i = 0; i < effects.length; i++) {
            int z = oz + 5 + i * 3;
            Block barBlock = TechLightsRegistries.TECH_BAR.get();
            BlockState barState = barBlock.defaultBlockState()
                    .setValue(AbstractTechLightBlock.ON, true)
                    .setValue(AbstractTechLightBlock.MAX_LUM, 15)
                    .setValue(AbstractTechLightBlock.DIRECTION, TechLightDirection.WEST)
                    .setValue(AbstractTechBarBlock.COLOR, TechLightColorProperty.CYAN);
            BlockPos barPos = new BlockPos(effWallX, oy + 2, z);
            level.setBlock(barPos, AbstractTechBarBlock.withEffect(barState, effects[i]), 3);
            if (level.getBlockEntity(barPos) instanceof AbstractTechLightBlockEntity lightBe) {
                lightBe.applyEffect(effects[i]);
            }
        }

        // 4. Pre-linked Tech Switch + 5 linked lights along the west wall
        int swWallX = ox + 2;
        BlockPos switchPos = new BlockPos(swWallX, oy + 2, oz + 5);
        BlockState switchState = TechLightsRegistries.SWITCH_BLOCK.get().defaultBlockState()
                .setValue(AbstractSwitchBlock.ON, true)
                .setValue(AbstractSwitchBlock.DIRECTION, TechLightDirection.EAST);
        level.setBlock(switchPos, switchState, 3);
        String switchId = UUID.randomUUID().toString();
        if (level.getBlockEntity(switchPos) instanceof AbstractSwitchBlockEntity switchBe) {
            switchBe.setSwitchId(switchId);
            for (int i = 1; i <= 5; i++) {
                BlockPos lPos = new BlockPos(swWallX, oy + 2, oz + 5 + i * 2);
                BlockState lState = TechLightsRegistries.getLightBlock(TechLightStyle.BULKHEAD, TechLightColor.GOLD).defaultBlockState()
                        .setValue(AbstractTechLightBlock.ON, true)
                        .setValue(AbstractTechLightBlock.MAX_LUM, 15)
                        .setValue(AbstractTechLightBlock.DIRECTION, TechLightDirection.EAST);
                level.setBlock(lPos, lState, 3);
                if (level.getBlockEntity(lPos) instanceof AbstractTechLightBlockEntity lightBe) {
                    lightBe.setSwitchId(switchId);
                }
                switchBe.addLinkedLight(lPos);
            }
        }
    }
}
