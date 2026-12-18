// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.event.player.PlayerInteractEvent;
import net.minecraft.world.phys.AABB;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.EntityType;

public class BoatItem extends Item
{
    private final EntityType<? extends AbstractBoat> entityType;
    
    public BoatItem(final EntityType<? extends AbstractBoat> entityType, final Properties properties) {
        super(properties);
        this.entityType = entityType;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final BlockHitResult playerPovHitResult = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (playerPovHitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }
        final Vec3 viewVector = player.getViewVector(1.0f);
        final double d = 5.0;
        final List<Entity> entities = level.getEntities(player, player.getBoundingBox().expandTowards(viewVector.scale(5.0)).inflate(1.0), EntitySelector.CAN_BE_PICKED);
        if (!entities.isEmpty()) {
            final Vec3 eyePosition = player.getEyePosition();
            for (final Entity entity : entities) {
                final AABB aabb = entity.getBoundingBox().inflate(entity.getPickRadius());
                if (aabb.contains(eyePosition)) {
                    return InteractionResult.PASS;
                }
            }
        }
        if (playerPovHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, playerPovHitResult.getBlockPos(), playerPovHitResult.getDirection(), itemInHand, false, hand, playerPovHitResult.getLocation(), InteractSource.PLACE_BOAT);
        if (event.isCancelled()) {
            return InteractionResult.PASS;
        }
        final AbstractBoat boat = this.getBoat(level, playerPovHitResult, itemInHand, player);
        if (boat == null) {
            return InteractionResult.FAIL;
        }
        boat.setYRot(player.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            if (CraftEventFactory.callEntityPlaceEvent(level, playerPovHitResult.getBlockPos(), player.getDirection(), player, boat, hand).isCancelled()) {
                return InteractionResult.FAIL;
            }
            if (!level.addFreshEntity(boat)) {
                return InteractionResult.PASS;
            }
            level.gameEvent(player, GameEvent.ENTITY_PLACE, playerPovHitResult.getLocation());
            itemInHand.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
    
    private AbstractBoat getBoat(final Level level, final HitResult hitResult, final ItemStack stack, final Player player) {
        final AbstractBoat abstractBoat = (AbstractBoat)this.entityType.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (abstractBoat != null) {
            final Vec3 location = hitResult.getLocation();
            abstractBoat.setInitialPos(location.x, location.y, location.z);
            if (level instanceof final ServerLevel serverLevel) {
                EntityType.createDefaultStackConfig(serverLevel, stack, player).accept(abstractBoat);
            }
        }
        return abstractBoat;
    }
}
