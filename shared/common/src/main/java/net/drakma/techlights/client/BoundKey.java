package net.drakma.techlights.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.client.KeyMapping;

/** Reads a key mapping's physical key. Without a loader patch the game tells only one mapping per key about a press. */
public final class BoundKey {
    private BoundKey() {
    }

    public static boolean isDown(KeyMapping mapping) {
        InputConstants.Key key = InputConstants.getKey(mapping.saveString());
        if (key.equals(InputConstants.UNKNOWN)) {
            return false;
        }
        return key.getType() == mapping.getDefaultKey().getType()
                ? VersionBridge.get().isClientKeyDown(key.getValue()) : mapping.isDown();
    }
}
