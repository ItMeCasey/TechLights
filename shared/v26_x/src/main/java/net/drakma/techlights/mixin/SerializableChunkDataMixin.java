package net.drakma.techlights.mixin;

import net.drakma.techlights.block.BarSaveConverter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SerializableChunkData.class)
abstract class SerializableChunkDataMixin {
    @Inject(method = "parse", at = @At("HEAD"))
    private static void techlights$convertBars(LevelHeightAccessor height, PalettedContainerFactory factory, CompoundTag chunk,
                                               CallbackInfoReturnable<SerializableChunkData> cir) {
        BarSaveConverter.chunk(chunk);
    }
}
