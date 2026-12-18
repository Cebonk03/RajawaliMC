// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.EntityType;

public class MinecartItem extends Item
{
    private final EntityType<? extends AbstractMinecart> type;
    
    public MinecartItem(final EntityType<? extends AbstractMinecart> type, final Properties properties) {
        super(properties);
        this.type = type;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (!blockState.is(BlockTags.RAILS)) {
            return InteractionResult.FAIL;
        }
        final ItemStack itemInHand = context.getItemInHand();
        final RailShape railShape = (blockState.getBlock() instanceof BaseRailBlock) ? blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty()) : RailShape.NORTH_SOUTH;
        double d = 0.0;
        if (railShape.isSlope()) {
            d = 0.5;
        }
        final Vec3 vec3 = new Vec3(clickedPos.getX() + 0.5, clickedPos.getY() + 0.0625 + d, clickedPos.getZ() + 0.5);
        final AbstractMinecart abstractMinecart = AbstractMinecart.createMinecart(level, vec3.x, vec3.y, vec3.z, this.type, EntitySpawnReason.DISPENSER, itemInHand, context.getPlayer());
        if (abstractMinecart == null) {
            return InteractionResult.FAIL;
        }
        if (AbstractMinecart.useExperimentalMovement(level)) {
            for (final Entity entity : level.getEntities(null, abstractMinecart.getBoundingBox())) {
                if (entity instanceof AbstractMinecart) {
                    return InteractionResult.FAIL;
                }
            }
        }
        if (level instanceof final ServerLevel serverLevel) {
            if (CraftEventFactory.callEntityPlaceEvent(context, abstractMinecart).isCancelled()) {
                if (context.getPlayer() != null) {
                    context.getPlayer().containerMenu.forceHeldSlot(context.getHand());
                }
                return InteractionResult.FAIL;
            }
            if (!serverLevel.addFreshEntity(abstractMinecart)) {
                return InteractionResult.PASS;
            }
            serverLevel.gameEvent(GameEvent.ENTITY_PLACE, clickedPos, GameEvent.Context.of(context.getPlayer(), serverLevel.getBlockState(clickedPos.below())));
        }
        itemInHand.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
