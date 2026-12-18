// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class ArmorStandItem extends Item
{
    public ArmorStandItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Direction clickedFace = context.getClickedFace();
        if (clickedFace == Direction.DOWN) {
            return InteractionResult.FAIL;
        }
        final Level level = context.getLevel();
        final BlockPlaceContext blockPlaceContext = new BlockPlaceContext(context);
        final BlockPos clickedPos = blockPlaceContext.getClickedPos();
        final ItemStack itemInHand = context.getItemInHand();
        final Vec3 vec3 = Vec3.atBottomCenterOf(clickedPos);
        final AABB aabb = EntityType.ARMOR_STAND.getDimensions().makeBoundingBox(vec3.x(), vec3.y(), vec3.z());
        if (level.noCollision(null, aabb) && level.getEntities(null, aabb).isEmpty()) {
            if (level instanceof final ServerLevel serverLevel) {
                final Consumer<ArmorStand> consumer = EntityType.createDefaultStackConfig(serverLevel, itemInHand, context.getPlayer());
                final ArmorStand armorStand = EntityType.ARMOR_STAND.create(serverLevel, consumer, clickedPos, EntitySpawnReason.SPAWN_ITEM_USE, true, true);
                if (armorStand == null) {
                    return InteractionResult.FAIL;
                }
                final float f = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180.0f) + 22.5f) / 45.0f) * 45.0f;
                armorStand.snapTo(armorStand.getX(), armorStand.getY(), armorStand.getZ(), f, 0.0f);
                if (CraftEventFactory.callEntityPlaceEvent(context, armorStand).isCancelled()) {
                    if (context.getPlayer() != null) {
                        context.getPlayer().containerMenu.sendAllDataToRemote();
                    }
                    return InteractionResult.FAIL;
                }
                serverLevel.addFreshEntityWithPassengers(armorStand);
                level.playSound(null, armorStand.getX(), armorStand.getY(), armorStand.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75f, 0.8f);
                armorStand.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
            }
            itemInHand.shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
}
