package net.drakma.techlights.core;

/**
 * Animated visual effects supported by LED Light Bars.
 */
public enum LedStripEffect {
    SOLID("solid", "Solid"),
    STROBE("strobe", "Strobe"),
    PULSE("pulse", "Pulse"),
    RAINBOW_RUN("rainbow_run", "Rainbow Run"),
    CHASE("chase", "Chase"),
    ALARM("alarm", "Alarm");

    private final String id;
    private final String displayName;

    LedStripEffect(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public LedStripEffect next() {
        LedStripEffect[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
