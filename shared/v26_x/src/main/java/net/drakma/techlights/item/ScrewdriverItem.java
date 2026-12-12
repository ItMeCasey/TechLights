package net.drakma.techlights.item;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * MC 26.x ScrewdriverItem.
 */
public class ScrewdriverItem extends AbstractScrewdriverItem {

    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        super.onCraftedBy(stack, player);
        handleCrafted(stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        handleUseToggleMode(level, player, hand);
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        TechLightHelper.appendScrewdriverTooltips(tooltipAdder);
    }

    public ItemStack getRecipeRemainder(ItemStack stack) {
        return stack.copy();
    }
}
