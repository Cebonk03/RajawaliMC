// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.EquipmentSlot;
import java.util.Iterator;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.Lists;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.npc.villager.Villager;

public class ShowTradesToPlayer extends Behavior<Villager>
{
    private static final int MAX_LOOK_TIME = 900;
    private static final int STARTING_LOOK_TIME = 40;
    private ItemStack playerItemStack;
    private final List<ItemStack> displayItems;
    private int cycleCounter;
    private int displayIndex;
    private int lookTime;
    
    public ShowTradesToPlayer(final int minDuration, final int maxDuration) {
        super(ImmutableMap.of(MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT), minDuration, maxDuration);
        this.displayItems = (List<ItemStack>)Lists.newArrayList();
    }
    
    public boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        final Brain<?> brain = owner.getBrain();
        final Optional<LivingEntity> optionalLivingEntity = brain.getMemory(MemoryModuleType.INTERACTION_TARGET);
        if (optionalLivingEntity.isEmpty()) {
            return false;
        }
        final LivingEntity livingEntity = optionalLivingEntity.get();
        return livingEntity.getType() == EntityType.PLAYER && owner.isAlive() && livingEntity.isAlive() && !owner.isBaby() && owner.distanceToSqr(livingEntity) <= 17.0;
    }
    
    public boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.lookTime > 0 && this.checkExtraStartConditions(level, entity) && entity.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).isPresent();
    }
    
    public void start(final ServerLevel level, final Villager entity, final long gameTime) {
        super.start(level, entity, gameTime);
        this.lookAtTarget(entity);
        this.cycleCounter = 0;
        this.displayIndex = 0;
        this.lookTime = 40;
    }
    
    public void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        final LivingEntity livingEntity = this.lookAtTarget(owner);
        this.findItemsToDisplay(livingEntity, owner);
        if (!this.displayItems.isEmpty()) {
            this.displayCyclingItems(owner);
        }
        else {
            clearHeldItem(owner);
            this.lookTime = Math.min(this.lookTime, 40);
        }
        --this.lookTime;
    }
    
    public void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        super.stop(level, entity, gameTime);
        entity.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
        clearHeldItem(entity);
        this.playerItemStack = null;
    }
    
    private void findItemsToDisplay(final LivingEntity entity, final Villager villager) {
        boolean flag = false;
        final ItemStack mainHandItem = entity.getMainHandItem();
        if (this.playerItemStack == null || !ItemStack.isSameItem(this.playerItemStack, mainHandItem)) {
            this.playerItemStack = mainHandItem;
            flag = true;
            this.displayItems.clear();
        }
        if (flag && !this.playerItemStack.isEmpty()) {
            this.updateDisplayItems(villager);
            if (!this.displayItems.isEmpty()) {
                this.lookTime = 900;
                this.displayFirstItem(villager);
            }
        }
    }
    
    private void displayFirstItem(final Villager villager) {
        displayAsHeldItem(villager, this.displayItems.get(0));
    }
    
    private void updateDisplayItems(final Villager villager) {
        for (final MerchantOffer merchantOffer : villager.getOffers()) {
            if (!merchantOffer.isOutOfStock() && this.playerItemStackMatchesCostOfOffer(merchantOffer)) {
                this.displayItems.add(merchantOffer.assemble());
            }
        }
    }
    
    private boolean playerItemStackMatchesCostOfOffer(final MerchantOffer offer) {
        return ItemStack.isSameItem(this.playerItemStack, offer.getCostA()) || ItemStack.isSameItem(this.playerItemStack, offer.getCostB());
    }
    
    private static void clearHeldItem(final Villager villager) {
        villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        villager.setDropChance(EquipmentSlot.MAINHAND, 0.085f);
    }
    
    private static void displayAsHeldItem(final Villager villager, final ItemStack item) {
        villager.setItemSlot(EquipmentSlot.MAINHAND, item);
        villager.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }
    
    private LivingEntity lookAtTarget(final Villager villager) {
        final Brain<?> brain = villager.getBrain();
        final LivingEntity livingEntity = brain.getMemory(MemoryModuleType.INTERACTION_TARGET).get();
        brain.setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(livingEntity, true));
        return livingEntity;
    }
    
    private void displayCyclingItems(final Villager villager) {
        if (this.displayItems.size() >= 2 && ++this.cycleCounter >= 40) {
            ++this.displayIndex;
            this.cycleCounter = 0;
            if (this.displayIndex > this.displayItems.size() - 1) {
                this.displayIndex = 0;
            }
            displayAsHeldItem(villager, this.displayItems.get(this.displayIndex));
        }
    }
}
