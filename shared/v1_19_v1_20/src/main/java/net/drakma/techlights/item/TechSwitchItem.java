package net.drakma.techlights.item;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * MC 1.19.2 - 1.20.1 TechSwitchItem.
 */
public class TechSwitchItem extends AbstractTechSwitchItem {

    public TechSwitchItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, level, tooltipComponents, tooltipFlag);
        TechLightHelper.appendSwitchTooltips(tooltipComponents::add);
    }
}
