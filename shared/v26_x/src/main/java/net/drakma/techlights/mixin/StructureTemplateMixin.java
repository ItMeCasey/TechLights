package net.drakma.techlights.mixin;

import net.drakma.techlights.block.BarSaveConverter;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureTemplate.class)
abstract class StructureTemplateMixin {
    @Inject(method = "loadPalette", at = @At("HEAD"))
    private void techlights$convertBars(HolderGetter<Block> lookup, ListTag palette, ListTag blocks, CallbackInfo ci) {
        BarSaveConverter.structure(palette, blocks);
    }
}
