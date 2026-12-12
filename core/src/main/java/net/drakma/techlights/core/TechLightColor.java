package net.drakma.techlights.core;

/**
 * Canonical list of all 13 Tech Light color variants and their registry IDs.
 */
public enum TechLightColor {
    WHITE("tech_light_white", "tech_light", "white", "White", 255, 255, 255),
    BROWN("tech_light_brown_block", "tech_light_brown", "brown", "Brown", 96, 59, 31),
    RED("tech_light_red_block", "tech_light_red", "red", "Red", 143, 33, 33),
    ORANGE("tech_light_orange_block", "tech_light_orange", "orange", "Orange", 223, 96, 0),
    GOLD("tech_light_gold_block", "tech_light_gold", "gold", "Gold", 241, 175, 21),
    GREEN("tech_light_green_block", "tech_light_green", "green", "Green", 85, 255, 85),
    DARK_GREEN("tech_light_dark_green_block", "tech_light_dark_green", "dark_green", "Dark Green", 0, 170, 0),
    CYAN("tech_light_cyan_block", "tech_light_cyan", "cyan", "Cyan", 85, 255, 255),
    DARK_BLUE("tech_light_dark_blue_block", "tech_light_dark_blue", "dark_blue", "Dark Blue", 0, 0, 170),
    BLUE("tech_light_blue_block", "tech_light_blue", "blue", "Blue", 85, 85, 255),
    PURPLE("tech_light_purple_block", "tech_light_purple", "purple", "Purple", 101, 32, 157),
    MAGENTA("tech_light_magenta_block", "tech_light_magenta", "magenta", "Magenta", 169, 48, 159),
    PINK("tech_light_pink_block", "tech_light_pink", "pink", "Pink", 215, 100, 145);

    private final String blockId;
    private final String itemId;
    private final String colorSuffix;
    private final String displayName;
    private final int r;
    private final int g;
    private final int b;

    TechLightColor(String blockId, String itemId, String colorSuffix, String displayName, int r, int g, int b) {
        this.blockId = blockId;
        this.itemId = itemId;
        this.colorSuffix = colorSuffix;
        this.displayName = displayName;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public String blockId() {
        return blockId;
    }

    public String itemId() {
        return itemId;
    }

    public String colorSuffix() {
        return colorSuffix;
    }

    public String displayName() {
        return displayName;
    }

    public int r() {
        return r;
    }

    public int g() {
        return g;
    }

    public int b() {
        return b;
    }
}
