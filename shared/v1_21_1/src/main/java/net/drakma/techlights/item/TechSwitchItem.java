package net.drakma.techlights.item;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * MC 1.21.1 TechSwitchItem.
 */
public class TechSwitchItem extends AbstractTechSwitchItem {

    public TechSwitchItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        TechLightHelper.appendSwitchTooltips(tooltipComponents::add);
    }
}
