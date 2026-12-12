package net.drakma.techlights.block;

import net.drakma.techlights.core.TechLightColor;
import net.minecraft.util.StringRepresentable;

/**
 * Blockstate enum property for LED Light Bar color (13 colors).
 */
public enum TechLightColorProperty implements StringRepresentable {
    WHITE(TechLightColor.WHITE),
    BROWN(TechLightColor.BROWN),
    RED(TechLightColor.RED),
    ORANGE(TechLightColor.ORANGE),
    GOLD(TechLightColor.GOLD),
    GREEN(TechLightColor.GREEN),
    DARK_GREEN(TechLightColor.DARK_GREEN),
    CYAN(TechLightColor.CYAN),
    DARK_BLUE(TechLightColor.DARK_BLUE),
    BLUE(TechLightColor.BLUE),
    PURPLE(TechLightColor.PURPLE),
    MAGENTA(TechLightColor.MAGENTA),
    PINK(TechLightColor.PINK);

    private final TechLightColor color;

    TechLightColorProperty(TechLightColor color) {
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return color.colorSuffix();
    }

    public TechLightColor toCore() {
        return color;
    }

    public static TechLightColorProperty fromCore(TechLightColor color) {
        return values()[color.ordinal()];
    }
}
