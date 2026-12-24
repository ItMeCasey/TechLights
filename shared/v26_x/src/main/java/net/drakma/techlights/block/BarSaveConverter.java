package net.drakma.techlights.block;

import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.HashMap;
import java.util.Map;

/**
 * Up to 2026.12.8 an LED bar's effect was part of its block state. Reads it from saved chunks and structures and puts it
 * in the bar's block entity, before the game drops the property it no longer knows.
 */
public final class BarSaveConverter {
    private static final String BAR = "techlights:tech_bar";
    /** The block entity type all lights share. */
    private static final String BLOCK_ENTITY = "techlights:tech_light_white";
    private static final String EFFECT = AbstractTechLightBlockEntity.TAG_EFFECT;

    private BarSaveConverter() {
    }

    public static void chunk(CompoundTag chunk) {
        ListTag sections = chunk.getListOrEmpty("sections");
        Map<Long, CompoundTag> blockEntities = null;
        for (int i = 0; i < sections.size(); i++) {
            CompoundTag section = sections.getCompoundOrEmpty(i);
            CompoundTag states = section.getCompoundOrEmpty("block_states");
            String[] effects = effects(states.getListOrEmpty("palette"));
            if (effects == null) {
                continue;
            }
            if (blockEntities == null) {
                blockEntities = blockEntities(chunk);
            }
            int minX = chunk.getIntOr("xPos", 0) * 16;
            int minY = section.getByteOr("Y", (byte) 0) * 16;
            int minZ = chunk.getIntOr("zPos", 0) * 16;
            long[] data = states.getLongArray("data").orElse(null);
            int bits = Math.max(4, 32 - Integer.numberOfLeadingZeros(effects.length - 1));
            int perLong = 64 / bits;
            if (effects.length > 1 && (data == null || data.length < (4096 + perLong - 1) / perLong)) {
                continue;
            }
            for (int block = 0; block < 4096; block++) {
                int index = effects.length == 1 ? 0
                        : (int) (data[block / perLong] >>> (block % perLong * bits) & (1L << bits) - 1);
                if (index >= effects.length || effects[index] == null) {
                    continue;
                }
                int x = minX + (block & 15);
                int y = minY + (block >> 8);
                int z = minZ + (block >> 4 & 15);
                CompoundTag blockEntity = blockEntities.computeIfAbsent(key(x, y, z), ignored -> added(chunk, x, y, z));
                if (!blockEntity.contains(EFFECT)) {
                    blockEntity.putString(EFFECT, effects[index]);
                }
            }
        }
    }

    public static void structure(ListTag palette, ListTag blocks) {
        String[] effects = effects(palette);
        if (effects == null) {
            return;
        }
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag block = blocks.getCompoundOrEmpty(i);
            int index = block.getIntOr("state", 0);
            if (index < 0 || index >= effects.length || effects[index] == null) {
                continue;
            }
            CompoundTag blockEntity = block.getCompoundOrEmpty("nbt");
            if (!blockEntity.contains(EFFECT)) {
                blockEntity.putString(EFFECT, effects[index]);
                if (!blockEntity.contains("id")) {
                    blockEntity.putString("id", BLOCK_ENTITY);
                }
                block.put("nbt", blockEntity);
            }
        }
    }

    /** The effect of each palette entry that is an old bar, or null when there is none. */
    private static String[] effects(ListTag palette) {
        String[] effects = null;
        for (int i = 0; i < palette.size(); i++) {
            CompoundTag state = palette.getCompoundOrEmpty(i);
            // Minecraft 26.4 renamed both keys.
            if (!BAR.equals(state.getStringOr("Name", state.getStringOr("id", "")))) {
                continue;
            }
            String effect = state.getCompoundOrEmpty(state.contains("Properties") ? "Properties" : "properties").getStringOr(EFFECT, "");
            if (!effect.isEmpty()) {
                if (effects == null) {
                    effects = new String[palette.size()];
                }
                effects[i] = effect;
            }
        }
        return effects;
    }

    private static Map<Long, CompoundTag> blockEntities(CompoundTag chunk) {
        Map<Long, CompoundTag> found = new HashMap<>();
        chunk.getListOrEmpty("block_entities").compoundStream().forEach(tag ->
                found.put(key(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0)), tag));
        return found;
    }

    private static CompoundTag added(CompoundTag chunk, int x, int y, int z) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BLOCK_ENTITY);
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        ListTag list = chunk.getListOrEmpty("block_entities");
        list.add(tag);
        chunk.put("block_entities", list);
        return tag;
    }

    private static long key(int x, int y, int z) {
        return net.minecraft.core.BlockPos.asLong(x, y, z);
    }
}
