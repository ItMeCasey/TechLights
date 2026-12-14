package net.drakma.techlights.item;

import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Placement item for any Tech Light style and color variant.
 */
public class TechLightPlacementItem extends Item {
    private final TechLightStyle style;
    private final TechLightColor color;

    public TechLightPlacementItem(TechLightColor color, Properties properties) {
        this(TechLightStyle.COMPACT, color, properties);
    }

    public TechLightPlacementItem(TechLightStyle style, TechLightColor color, Properties properties) {
        super(VersionBridge.get().withItemId(properties, style == TechLightStyle.BAR ? "tech_bar" : style.itemId(color)));
        this.style = style;
        this.color = color;
    }

    public TechLightStyle getStyle() {
        return style;
    }

    public TechLightColor getColor() {
        return color;
    }

    public BlockState placementState() {
        Block block = style == TechLightStyle.BAR
                ? TechLightsRegistries.TECH_BAR.get()
                : TechLightsRegistries.getLightBlock(style, color);
        return block.defaultBlockState().setValue(AbstractTechLightBlock.ON, true);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState state = placementState();
        BlockPos placed = TechLightHelper.placeOnClickedFace(context, state);
        return placed != null ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
