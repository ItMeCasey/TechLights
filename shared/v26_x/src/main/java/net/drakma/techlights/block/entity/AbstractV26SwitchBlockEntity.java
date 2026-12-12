package net.drakma.techlights.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * MC 26.x SwitchBlockEntity base.
 */
public abstract class AbstractV26SwitchBlockEntity extends AbstractSwitchBlockEntity {

    protected AbstractV26SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        setSwitchId(input.getStringOr(TAG_SWITCH_ID, ""));
        setLinkedLightsFromString(input.getStringOr(TAG_LINKED_LIGHTS, ""));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString(TAG_SWITCH_ID, getSwitchId());
        output.putString(TAG_LINKED_LIGHTS, getLinkedLightsAsString());
    }
}
