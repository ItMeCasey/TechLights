package net.drakma.techlights.client;

import net.drakma.techlights.world.ShowcaseBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Dev-only showcase world launcher for NeoForge 26.1.2.
 */
public final class NeoForgeShowcaseHook {
    private NeoForgeShowcaseHook() {
    }

    public static void init() {
        if (!"true".equals(System.getProperty("techlights.buildShowcase"))) {
            return;
        }
        final boolean[] started = {false};
        final boolean[] built = {false};
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!started[0] && mc.screen != null && mc.level == null) {
                started[0] = true;
                String folder = "TechLights_Showcase";
                if (mc.getLevelSource().levelExists(folder)) {
                    mc.createWorldOpenFlows().openWorld(folder, () -> {});
                } else {
                    mc.createWorldOpenFlows().createFreshLevel(
                            folder,
                            new LevelSettings("TechLights Showcase", GameType.CREATIVE,
                                    new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                                    true, WorldDataConfiguration.DEFAULT),
                            new WorldOptions(0L, false, false),
                            WorldPresets::createFlatWorldDimensions,
                            mc.screen
                    );
                }
            } else if (started[0] && !built[0] && mc.level != null && mc.player != null && mc.getSingleplayerServer() != null) {
                built[0] = true;
                mc.getSingleplayerServer().execute(() -> {
                    ServerLevel srvLevel = mc.getSingleplayerServer().overworld();
                    BlockPos origin = new BlockPos(-16, -60, -2);
                    ShowcaseBuilder.buildGallery(srvLevel, origin);
                    ServerPlayer sp = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                    if (sp != null) {
                        sp.teleportTo(origin.getX() + 16.5, origin.getY() + 1.0, origin.getZ() + 2.5);
                    }
                });
            }
        });
    }
}
