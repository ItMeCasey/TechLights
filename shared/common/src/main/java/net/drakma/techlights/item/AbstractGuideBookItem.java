package net.drakma.techlights.item;

import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Shared base for the Tech Lights Guide Book.
 */
public abstract class AbstractGuideBookItem extends Item {
    protected AbstractGuideBookItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties.stacksTo(1), "lighting_guide"));
    }

    protected static void openGuideOnClient(Level level) {
        if (level.isClientSide()) {
            PlatformBridge.get().openGuideBookScreen();
        }
    }
}
