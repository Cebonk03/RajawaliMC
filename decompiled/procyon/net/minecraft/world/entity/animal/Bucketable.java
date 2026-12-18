// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal;

import net.minecraft.world.level.Level;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Mob;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public interface Bucketable
{
    boolean fromBucket();
    
    void setFromBucket(final boolean p0);
    
    void saveToBucketTag(final ItemStack p0);
    
    void loadFromBucketTag(final CompoundTag p0);
    
    ItemStack getBucketItemStack();
    
    SoundEvent getPickupSound();
    
    @Deprecated
    default void saveDefaultDataToBucketTag(final Mob mob, final ItemStack bucket) {
        bucket.copyFrom(DataComponents.CUSTOM_NAME, mob);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, compoundTag -> {
            if (mob.isNoAi()) {
                compoundTag.putBoolean("NoAI", mob.isNoAi());
            }
            if (mob.isSilent()) {
                compoundTag.putBoolean("Silent", mob.isSilent());
            }
            if (mob.isNoGravity()) {
                compoundTag.putBoolean("NoGravity", mob.isNoGravity());
            }
            if (mob.hasGlowingTag()) {
                compoundTag.putBoolean("Glowing", mob.hasGlowingTag());
            }
            if (mob.isInvulnerable()) {
                compoundTag.putBoolean("Invulnerable", mob.isInvulnerable());
            }
            compoundTag.putFloat("Health", mob.getHealth());
        });
    }
    
    @Deprecated
    default void loadDefaultDataFromBucketTag(final Mob mob, final CompoundTag tag) {
        final Optional<Boolean> boolean1 = tag.getBoolean("NoAI");
        Objects.requireNonNull(mob);
        boolean1.ifPresent(mob::setNoAi);
        final Optional<Boolean> boolean2 = tag.getBoolean("Silent");
        Objects.requireNonNull(mob);
        boolean2.ifPresent(mob::setSilent);
        final Optional<Boolean> boolean3 = tag.getBoolean("NoGravity");
        Objects.requireNonNull(mob);
        boolean3.ifPresent(mob::setNoGravity);
        final Optional<Boolean> boolean4 = tag.getBoolean("Glowing");
        Objects.requireNonNull(mob);
        boolean4.ifPresent(mob::setGlowingTag);
        final Optional<Boolean> boolean5 = tag.getBoolean("Invulnerable");
        Objects.requireNonNull(mob);
        boolean5.ifPresent(mob::setInvulnerable);
        final Optional<Float> float1 = tag.getFloat("Health");
        Objects.requireNonNull(mob);
        float1.ifPresent(mob::setHealth);
    }
    
    default <T extends LivingEntity & Bucketable> Optional<InteractionResult> bucketMobPickup(final Player player, final InteractionHand hand, final T entity) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.getItem() != Items.WATER_BUCKET || !entity.isAlive()) {
            return Optional.empty();
        }
        ItemStack bucketItemStack = entity.getBucketItemStack();
        entity.saveToBucketTag(bucketItemStack);
        final PlayerBucketEntityEvent playerBucketFishEvent = CraftEventFactory.callPlayerFishBucketEvent(entity, player, itemInHand, bucketItemStack, hand);
        bucketItemStack = CraftItemStack.asNMSCopy(playerBucketFishEvent.getEntityBucket());
        if (playerBucketFishEvent.isCancelled()) {
            if (player.hasInfiniteMaterials() || itemInHand.getCount() > 1) {
                player.containerMenu.sendAllDataToRemote();
            }
            else {
                player.containerMenu.forceHeldSlot(hand);
            }
            entity.resendPossiblyDesyncedEntityData((ServerPlayer)player);
            return (Optional<InteractionResult>)Optional.of(InteractionResult.FAIL);
        }
        entity.playSound(entity.getPickupSound(), 1.0f, 1.0f);
        final ItemStack itemStack = ItemUtils.createFilledResult(itemInHand, player, bucketItemStack, false);
        player.setItemInHand(hand, itemStack);
        final Level level = entity.level();
        if (!level.isClientSide()) {
            CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer)player, bucketItemStack);
        }
        entity.discard(EntityRemoveEvent.Cause.PICKUP);
        return (Optional<InteractionResult>)Optional.of(InteractionResult.SUCCESS);
    }
}
