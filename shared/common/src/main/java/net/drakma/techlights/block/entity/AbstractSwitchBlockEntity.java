package net.drakma.techlights.block.entity;

import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Base BlockEntity for the Tech Switch block. Stores the switch's unique UUID and linked light positions.
 */
public abstract class AbstractSwitchBlockEntity extends BlockEntity {
    public static final String TAG_SWITCH_ID = "switch_id";
    public static final String TAG_SWITCH_POS = "switch_pos";
    public static final String TAG_LINKED_LIGHTS = "linked_lights";

    private String switchId = "";
    private final Set<BlockPos> linkedLights = new LinkedHashSet<>();

    protected AbstractSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(TechLightsRegistries.SWITCH_BLOCK_ENTITY.get(), pos, state);
    }

    public String getSwitchId() {
        return switchId == null ? "" : switchId;
    }

    public void setSwitchId(String switchId) {
        this.switchId = switchId == null ? "" : switchId;
        markUpdated();
    }

    public Set<BlockPos> getLinkedLights() {
        return Collections.unmodifiableSet(linkedLights);
    }

    public void addLinkedLight(BlockPos pos) {
        if (linkedLights.add(pos.immutable())) {
            markUpdated();
        }
    }

    public void removeLinkedLight(BlockPos pos) {
        if (linkedLights.remove(pos)) {
            markUpdated();
        }
    }

    protected void setLinkedLightsFromString(String serialized) {
        linkedLights.clear();
        if (serialized == null || serialized.isEmpty()) {
            return;
        }
        for (String part : serialized.split(",")) {
            if (!part.isEmpty()) {
                try {
                    linkedLights.add(BlockPos.of(Long.parseLong(part)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    protected String getLinkedLightsAsString() {
        if (linkedLights.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (BlockPos pos : linkedLights) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(pos.asLong());
        }
        return sb.toString();
    }

    public void replaceLinkedLights(Collection<BlockPos> validPositions) {
        linkedLights.clear();
        for (BlockPos pos : validPositions) {
            linkedLights.add(pos.immutable());
        }
        markUpdated();
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
