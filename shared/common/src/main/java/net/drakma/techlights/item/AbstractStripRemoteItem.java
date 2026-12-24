package net.drakma.techlights.item;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared base for the modern RGBA remote control for LED Light Bars (tech_bar).
 */
public abstract class AbstractStripRemoteItem extends Item {
    private static final String TAG_TARGET_POS = "target_pos";

    protected AbstractStripRemoteItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties.stacksTo(1), "strip_remote"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        if (state.getBlock() instanceof AbstractTechBarBlock) {
            ItemStack stack = context.getItemInHand();
            VersionBridge.get().setCustomString(stack, TAG_TARGET_POS, Long.toString(pos.asLong()));
            if (level.isClientSide()) {
                openGuiForState(level, pos, state);
            } else {
                TechLightHelper.sendActionBar(player, "§bLED Strip Remote paired");
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    protected boolean handleAirUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String rawPos = VersionBridge.get().getCustomString(stack, TAG_TARGET_POS);
        if (rawPos == null || rawPos.isEmpty()) {
            if (!level.isClientSide()) {
                TechLightHelper.sendActionBar(player, "§eRight-click an LED Light Bar first to pair the remote");
            }
            return false;
        }
        try {
            BlockPos pos = BlockPos.of(Long.parseLong(rawPos));
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof AbstractTechBarBlock) {
                if (level.isClientSide()) {
                    openGuiForState(level, pos, state);
                }
                return true;
            }
            if (!level.isClientSide()) {
                TechLightHelper.sendActionBar(player, "§cPaired LED Light Bar not found at " + pos.toShortString());
            }
        } catch (NumberFormatException ignored) {
            if (!level.isClientSide()) {
                TechLightHelper.sendActionBar(player, "§eRight-click an LED Light Bar first to pair the remote");
            }
        }
        return false;
    }

    private static void openGuiForState(Level level, BlockPos pos, BlockState state) {
        int alarm2 = TechLightColor.ORANGE.ordinal();
        boolean reverse = state.hasProperty(AbstractTechBarBlock.REVERSE) && state.getValue(AbstractTechBarBlock.REVERSE);
        if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity be) {
            alarm2 = be.getAlarmColor2Ordinal();
            if (!state.hasProperty(AbstractTechBarBlock.REVERSE)) {
                reverse = be.isReverseDir();
            }
        }
        PlatformBridge.get().openStripRemoteScreen(
                pos,
                state.getValue(AbstractTechLightBlock.ON),
                state.getValue(AbstractTechBarBlock.COLOR).ordinal(),
                alarm2,
                AbstractTechBarBlock.effect(state, level.getBlockEntity(pos)).ordinal(),
                state.getValue(AbstractTechLightBlock.MAX_LUM),
                reverse
        );
    }
}
