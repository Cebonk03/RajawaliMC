// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import org.bukkit.inventory.EquipmentSlot;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.Hanging;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.world.entity.Leashable;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class LeadItem extends Item
{
    public LeadItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (blockState.is(BlockTags.FENCES)) {
            final Player player = context.getPlayer();
            if (!level.isClientSide() && player != null) {
                return bindPlayerMobs(player, level, clickedPos, context.getHand());
            }
        }
        return InteractionResult.PASS;
    }
    
    public static InteractionResult bindPlayerMobs(final Player player, final Level level, final BlockPos pos, final InteractionHand interactionHand) {
        LeashFenceKnotEntity leashFenceKnotEntity = null;
        final List<Leashable> list = Leashable.leashableInArea(level, Vec3.atCenterOf(pos), leashable1 -> leashable1.getLeashHolder() == player);
        boolean flag = false;
        for (final Leashable leashable : list) {
            if (leashFenceKnotEntity == null) {
                final MutableBoolean created = new MutableBoolean(false);
                leashFenceKnotEntity = LeashFenceKnotEntity.getOrCreateKnot(level, pos, created);
                if (created.booleanValue()) {
                    final EquipmentSlot hand = CraftEquipmentSlot.getHand(interactionHand);
                    final HangingPlaceEvent event = new HangingPlaceEvent((Hanging)leashFenceKnotEntity.getBukkitEntity(), (player != null) ? ((org.bukkit.entity.Player)player.getBukkitEntity()) : null, CraftBlock.at(level, pos), BlockFace.SELF, hand);
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        leashFenceKnotEntity.discard(null);
                        return InteractionResult.PASS;
                    }
                }
                leashFenceKnotEntity.playPlacementSound();
            }
            if (leashable.canHaveALeashAttachedTo(leashFenceKnotEntity) && CraftEventFactory.handlePlayerLeashEntityEvent(leashable, leashFenceKnotEntity, player, interactionHand)) {
                leashable.setLeashedTo(leashFenceKnotEntity, true);
                flag = true;
            }
        }
        if (flag) {
            level.gameEvent(GameEvent.BLOCK_ATTACH, pos, GameEvent.Context.of(player));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (leashFenceKnotEntity != null) {
            leashFenceKnotEntity.discard(null);
        }
        return InteractionResult.PASS;
    }
    
    public static InteractionResult bindPlayerMobs(final Player player, final Level world, final BlockPos pos) {
        return bindPlayerMobs(player, world, pos, InteractionHand.MAIN_HAND);
    }
}
