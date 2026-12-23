package net.drakma.techlights.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/** The rotate key, listed in Controls. */
public final class RotateKey {
    public static final KeyMapping MAPPING =
            new KeyMapping("key.techlights.rotate", InputConstants.KEY_R, "key.categories.techlights");

    private RotateKey() {
    }
}
