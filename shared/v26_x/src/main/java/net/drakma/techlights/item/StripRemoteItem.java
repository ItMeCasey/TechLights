package net.drakma.techlights.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * MC 26.x StripRemoteItem.
 */
public class StripRemoteItem extends AbstractStripRemoteItem {

    public StripRemoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return handleAirUse(level, player, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
