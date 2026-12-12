package net.drakma.techlights.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;

/**
 * MC 1.19.2 - 1.20.1 client GUI helper.
 */
public final class ClientGuiHelper {
    private ClientGuiHelper() {
    }

    public static void openStripRemoteScreen(BlockPos pos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        Minecraft.getInstance().setScreen(new StripRemoteScreen(pos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir));
    }

    public static void openBeaconScreen(BlockPos pos, int beamCount, int speed) {
        Minecraft.getInstance().setScreen(new BeaconSettingsScreen(pos, beamCount, speed));
    }

    public static void openGuideBookScreen() {
        Minecraft.getInstance().setScreen(new GuideBookScreen());
    }

    public static boolean isControlDown() {
        return Screen.hasControlDown();
    }
}
