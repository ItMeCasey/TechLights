package net.drakma.techlights.core;

/**
 * All 8 Tech Light form-factor styles.
 */
public enum TechLightStyle {
    COMPACT("tech_light", "Tech Light", false),
    BAR("tech_bar", "LED Light Bar", true),
    BULKHEAD("tech_bulkhead", "Industrial Bulkhead", false),
    PANEL("tech_panel", "Recessed Light Panel", false),
    PENDANT("tech_pendant", "Hanging Pendant Light", false),
    FLOODLIGHT("tech_floodlight", "Floodlight", false),
    CORNER("tech_corner", "Corner Trim Light", false),
    BEACON("tech_beacon", "Hazard Beacon", false);

    private final String prefix;
    private final String displayName;
    private final boolean hasEffects;

    TechLightStyle(String prefix, String displayName, boolean hasEffects) {
        this.prefix = prefix;
        this.displayName = displayName;
        this.hasEffects = hasEffects;
    }

    public String prefix() {
        return prefix;
    }

    public String displayName() {
        return displayName;
    }

    public boolean hasEffects() {
        return hasEffects;
    }

    public String blockId(TechLightColor color) {
        return this == COMPACT ? color.blockId() : prefix + "_" + color.colorSuffix();
    }

    public String itemId(TechLightColor color) {
        return this == COMPACT ? color.itemId() : prefix + "_" + color.colorSuffix();
    }
}
