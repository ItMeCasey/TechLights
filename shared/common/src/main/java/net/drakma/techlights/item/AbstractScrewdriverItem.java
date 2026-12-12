package net.drakma.techlights.item;

import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.block.entity.AbstractSwitchBlockEntity;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.core.TechLightsConfig;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Shared implementation for the Screwdriver tool.
 */
public abstract class AbstractScrewdriverItem extends Item {
    private static final String TAG_MODE = "mode";

    protected AbstractScrewdriverItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties.stacksTo(1), "screwdriver"));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return 0f;
    }

    protected void handleCrafted(ItemStack stack) {
        VersionBridge.get().setCustomString(stack, TAG_MODE, "connect");
    }

    protected void handleUseToggleMode(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player.isShiftKeyDown()) {
            String mode = VersionBridge.get().getCustomString(stack, TAG_MODE);
            if ("connect".equals(mode)) {
                VersionBridge.get().setCustomString(stack, TAG_MODE, "disconnect");
                TechLightHelper.sendActionBar(player, "§7Mode: §cDisconnect §r(right click on light then right click on switch)");
            } else {
                VersionBridge.get().setCustomString(stack, TAG_MODE, "connect");
                TechLightHelper.sendActionBar(player, "§7Mode: §aConnect §r(right click on switch then right click on light)");
            }
        }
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
        ItemStack screwdriver = context.getItemInHand();

        if (level.isClientSide()
                && state.getBlock() instanceof AbstractTechLightBlock lightBlock
                && lightBlock.getStyle() == TechLightStyle.BEACON
                && PlatformBridge.get().isControlDown()) {
            int beams = 2;
            int speed = 4;
            if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity lightBe) {
                beams = lightBe.getBeamCount();
                speed = lightBe.getBeaconSpeed();
            }
            PlatformBridge.get().openBeaconScreen(pos, beams, speed);
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide()) {
            if (state.is(TechLightHelper.TECHLIGHTS_TAG)) {
                if (player.isShiftKeyDown()) {
                    int nextLum = state.getValue(AbstractTechLightBlock.MAX_LUM) + 1;
                    if (nextLum > 15) {
                        nextLum = 1;
                    }
                    level.setBlock(pos, state.setValue(AbstractTechLightBlock.MAX_LUM, nextLum), 3);
                    TechLightHelper.sendActionBar(player, "Luminance set to §6" + nextLum);
                    return InteractionResult.SUCCESS;
                }
            } else if (state.is(TechLightHelper.SWITCH_TAG)) {
                if (player.isShiftKeyDown()) {
                    if (level.getBlockEntity(pos) instanceof AbstractSwitchBlockEntity switchBe) {
                        String switchId = switchBe.getSwitchId();
                        double radius = TechLightsConfig.get().getSwitchRadius();
                        List<BlockPos> valid = new ArrayList<>();
                        boolean pruned = false;
                        int lastLum = -1;
                        for (BlockPos targetPos : switchBe.getLinkedLights()) {
                            if (!level.isLoaded(targetPos)) {
                                valid.add(targetPos);
                                continue;
                            }
                            BlockState targetState = level.getBlockState(targetPos);
                            if (targetState.is(TechLightHelper.TECHLIGHTS_TAG)
                                    && level.getBlockEntity(targetPos) instanceof AbstractTechLightBlockEntity lightBe
                                    && switchId.equals(lightBe.getSwitchId())) {
                                valid.add(targetPos);
                                if (pos.closerThan(targetPos, radius)) {
                                    int nextLum = targetState.getValue(AbstractTechLightBlock.MAX_LUM) + 1;
                                    if (nextLum > 15) {
                                        nextLum = 1;
                                    }
                                    lastLum = nextLum;
                                    for (BlockPos barPos : TechLightHelper.collectConnectedBars(level, targetPos, targetState)) {
                                        BlockState bs = level.getBlockState(barPos);
                                        if (bs.hasProperty(AbstractTechLightBlock.MAX_LUM)) {
                                            level.setBlock(barPos, bs.setValue(AbstractTechLightBlock.MAX_LUM, nextLum), 3);
                                        }
                                    }
                                }
                            } else {
                                pruned = true;
                            }
                        }
                        if (pruned) {
                            switchBe.replaceLinkedLights(valid);
                        }
                        if (lastLum > 0) {
                            TechLightHelper.sendActionBar(player, "Linked lights luminance set to §6" + lastLum);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }

        // Control+Right-Click linking/copying (handled safely when client or server)
        if (level.isClientSide() && VersionBridge.get().isClientControlDown()) {
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide() && !player.isShiftKeyDown()) {
            if (state.is(TechLightHelper.SWITCH_TAG)) {
                AbstractSwitchBlock.copySwitchIdToScrewdriver(level, pos, player, screwdriver);
                return InteractionResult.SUCCESS;
            } else if (state.is(TechLightHelper.TECHLIGHTS_TAG)) {
                AbstractTechLightBlock.linkOrUnlink(level, pos, player, screwdriver);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
