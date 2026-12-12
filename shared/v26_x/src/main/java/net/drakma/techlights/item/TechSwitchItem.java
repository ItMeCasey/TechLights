package net.drakma.techlights.item;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * MC 26.x TechSwitchItem.
 */
public class TechSwitchItem extends AbstractTechSwitchItem {

    public TechSwitchItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        TechLightHelper.appendSwitchTooltips(tooltipAdder);
    }
}
