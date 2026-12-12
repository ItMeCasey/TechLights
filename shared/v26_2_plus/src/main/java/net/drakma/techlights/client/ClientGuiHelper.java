package net.drakma.techlights.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientGuiHelper {
    private ClientGuiHelper() {
    }

    public static void openStripRemoteScreen(BlockPos pos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
        Minecraft.getInstance().setScreenAndShow(new StripRemoteScreen(pos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir));
    }

    public static void openBeaconScreen(BlockPos pos, int beamCount, int speed) {
        Minecraft.getInstance().setScreenAndShow(new BeaconSettingsScreen(pos, beamCount, speed));
    }

    public static void openGuideBookScreen() {
        Minecraft.getInstance().setScreenAndShow(new GuideBookScreen());
    }

    public static boolean isControlDown() {
        return Minecraft.getInstance().hasControlDown();
    }
}
