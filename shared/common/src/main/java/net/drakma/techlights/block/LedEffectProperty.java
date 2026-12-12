package net.drakma.techlights.block;

import net.drakma.techlights.core.LedStripEffect;
import net.minecraft.util.StringRepresentable;

/**
 * Blockstate enum property for LED Light Bar effects.
 */
public enum LedEffectProperty implements StringRepresentable {
    SOLID(LedStripEffect.SOLID),
    STROBE(LedStripEffect.STROBE),
    PULSE(LedStripEffect.PULSE),
    RAINBOW_RUN(LedStripEffect.RAINBOW_RUN),
    CHASE(LedStripEffect.CHASE),
    ALARM(LedStripEffect.ALARM);

    private final LedStripEffect effect;

    LedEffectProperty(LedStripEffect effect) {
        this.effect = effect;
    }

    @Override
    public String getSerializedName() {
        return effect.id();
    }

    public String displayName() {
        return effect.displayName();
    }

    public LedStripEffect toCore() {
        return effect;
    }

    public LedEffectProperty next() {
        LedEffectProperty[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
