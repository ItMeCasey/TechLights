package net.drakma.techlights.platform;

import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Central registry references populated by each loader's entrypoint.
 */
public final class TechLightsRegistries {
    public static final String MOD_ID = "techlights";

    public static final Map<TechLightColor, Supplier<Block>> LIGHT_BLOCKS = new EnumMap<>(TechLightColor.class);
    public static final Map<TechLightColor, Supplier<Item>> LIGHT_ITEMS = new EnumMap<>(TechLightColor.class);

    public static final Map<TechLightStyle, Map<TechLightColor, Supplier<Block>>> STYLED_LIGHT_BLOCKS = new EnumMap<>(TechLightStyle.class);
    public static final Map<TechLightStyle, Map<TechLightColor, Supplier<Item>>> STYLED_LIGHT_ITEMS = new EnumMap<>(TechLightStyle.class);

    static {
        for (TechLightStyle style : TechLightStyle.values()) {
            STYLED_LIGHT_BLOCKS.put(style, new EnumMap<>(TechLightColor.class));
            STYLED_LIGHT_ITEMS.put(style, new EnumMap<>(TechLightColor.class));
        }
    }

    public static Block getLightBlock(TechLightStyle style, TechLightColor color) {
        if (style == TechLightStyle.COMPACT) {
            return LIGHT_BLOCKS.get(color).get();
        }
        return STYLED_LIGHT_BLOCKS.get(style).get(color).get();
    }

    public static Item getLightItem(TechLightStyle style, TechLightColor color) {
        if (style == TechLightStyle.COMPACT) {
            return LIGHT_ITEMS.get(color).get();
        }
        return STYLED_LIGHT_ITEMS.get(style).get(color).get();
    }

    public static Supplier<Block> TECH_BAR;
    public static Supplier<Item> TECH_BAR_ITEM;
    public static Supplier<Block> SWITCH_BLOCK;
    public static Supplier<Item> TECH_SWITCH;
    public static Supplier<Item> LIGHTING_GUIDE;
    public static Supplier<Item> SCREWDRIVER;
    public static Supplier<Item> STRIP_REMOTE;

    public static Supplier<BlockEntityType<?>> TECH_LIGHT_BLOCK_ENTITY;
    public static Supplier<BlockEntityType<?>> SWITCH_BLOCK_ENTITY;

    public static Supplier<SoundEvent> SOUND_TECH_LIGHT_PLACE;
    public static Supplier<SoundEvent> SOUND_TECH_LIGHT_BREAK;
    public static Supplier<SoundEvent> SOUND_SWITCH_ON;
    public static Supplier<SoundEvent> SOUND_SWITCH_OFF;
    public static Supplier<SoundEvent> SOUND_FLASHLIGHT_ON;
    public static Supplier<SoundEvent> SOUND_FLASHLIGHT_OFF;

    private TechLightsRegistries() {
    }
}
