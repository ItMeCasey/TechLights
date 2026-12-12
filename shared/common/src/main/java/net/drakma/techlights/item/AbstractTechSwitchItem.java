package net.drakma.techlights.item;

import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.block.entity.AbstractSwitchBlockEntity;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * Shared implementation for the Tech Switch placement item.
 */
public abstract class AbstractTechSwitchItem extends Item {

    protected AbstractTechSwitchItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties, "tech_switch"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState state = TechLightsRegistries.SWITCH_BLOCK.get().defaultBlockState()
                .setValue(AbstractSwitchBlock.ON, true);
        BlockPos placed = TechLightHelper.placeOnClickedFace(context, state);
        if (placed == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (!level.isClientSide() && level.getBlockEntity(placed) instanceof AbstractSwitchBlockEntity switchBe) {
            switchBe.setSwitchId(UUID.randomUUID().toString());
        }
        return InteractionResult.SUCCESS;
    }
}
