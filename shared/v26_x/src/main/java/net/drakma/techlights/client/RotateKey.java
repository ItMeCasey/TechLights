package net.drakma.techlights.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** The rotate key, listed in Controls. */
public final class RotateKey {
    public static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, "main");
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CATEGORY_ID);
    public static final KeyMapping MAPPING =
            new KeyMapping("key.techlights.rotate", InputConstants.KEY_R, CATEGORY);

    private RotateKey() {
    }
}
