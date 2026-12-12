package net.drakma.techlights.item;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * MC 1.21.1 ScrewdriverItem.
 */
public class ScrewdriverItem extends AbstractScrewdriverItem {

    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        handleCrafted(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        handleUseToggleMode(level, player, hand);
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        TechLightHelper.appendScrewdriverTooltips(tooltipComponents::add);
    }

    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copy();
    }

    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    public ItemStack getRecipeRemainder(ItemStack stack) {
        return stack.copy();
    }
}
