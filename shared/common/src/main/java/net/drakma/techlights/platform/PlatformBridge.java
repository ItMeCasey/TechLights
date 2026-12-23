package net.drakma.techlights.platform;

import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.network.StripControlData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Path;
import java.util.function.BiFunction;

/**
 * Abstraction over loader differences (Fabric, Forge, NeoForge).
 */
public interface PlatformBridge {

    Path getConfigDir();

    BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties);

    <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory,
            Block... blocks
    );

    void sendStripControl(StripControlData payload);

    void sendPlacementRotation(PlacementRotationData payload);

    void sendBeaconControl(BeaconControlData payload);

    void openStripRemoteScreen(BlockPos pos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir);

    void openBeaconScreen(BlockPos pos, int beamCount, int speed);

    void openGuideBookScreen();

    boolean isControlDown();

    boolean isRotateKeyDown();

    static PlatformBridge get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static PlatformBridge INSTANCE;

        public static void init(PlatformBridge bridge) {
            INSTANCE = bridge;
        }
    }
}
