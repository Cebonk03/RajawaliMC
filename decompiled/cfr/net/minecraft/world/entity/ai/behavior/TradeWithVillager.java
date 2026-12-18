/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TradeWithVillager
extends Behavior<Villager> {
    private static final Item[] WHEAT_SINGLETON_ARRAY = new Item[]{Items.WHEAT};
    private Item[] trades = null;
    private static transient /* synthetic */ String gHTzUEESPC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TradeWithVillager() {
        super(ImmutableMap.of(MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        return BehaviorUtils.targetIsValid(owner.getBrain(), MemoryModuleType.INTERACTION_TARGET, EntityType.VILLAGER);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager entity, long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }

    @Override
    protected void start(ServerLevel level, Villager entity, long gameTime) {
        Villager villager = (Villager)entity.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(entity, villager, 0.5f, 2);
        this.trades = TradeWithVillager.figureOutWhatIAmWillingToTrade(entity, villager);
    }

    @Override
    protected void tick(ServerLevel level, Villager owner, long gameTime) {
        Villager villager = (Villager)owner.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
        if (!(owner.distanceToSqr(villager) > 5.0)) {
            BehaviorUtils.lockGazeAndWalkToEachOther(owner, villager, 0.5f, 2);
            owner.gossip(level, villager, gameTime);
            boolean isFarmer = owner.getVillagerData().profession().is(VillagerProfession.FARMER);
            if (owner.hasExcessFood() && (isFarmer || villager.wantsMoreFood())) {
                TradeWithVillager.throwHalfStack(owner, Villager.FOOD_POINTS_KEY_ARRAY, villager);
            }
            if (isFarmer && owner.getInventory().countItem(Items.WHEAT) > Items.WHEAT.getDefaultMaxStackSize() / 2) {
                TradeWithVillager.throwHalfStack(owner, WHEAT_SINGLETON_ARRAY, villager);
            }
            if (this.trades != null && owner.getInventory().hasAnyOf(this.trades)) {
                TradeWithVillager.throwHalfStack(owner, this.trades, villager);
            }
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager entity, long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
    }

    private static Item[] figureOutWhatIAmWillingToTrade(Villager villager, Villager other) {
        Item[] immutableSet = other.getVillagerData().profession().value().requestedItems();
        if (immutableSet == null) {
            return null;
        }
        Item[] immutableSet2 = villager.getVillagerData().profession().value().requestedItems();
        if (immutableSet2 == null) {
            return immutableSet;
        }
        if (immutableSet == immutableSet2) {
            return null;
        }
        Item[] willingToTrade = new Item[immutableSet.length];
        int willingToTradeSize = 0;
        block0: for (Item item : immutableSet) {
            for (Item item2 : immutableSet2) {
                if (item == item2) continue block0;
            }
            willingToTrade[willingToTradeSize] = item;
            ++willingToTradeSize;
        }
        return Arrays.copyOf(willingToTrade, willingToTradeSize);
    }

    private static void throwHalfStack(Villager villager, Item[] stack, LivingEntity entity) {
        SimpleContainer inventory = villager.getInventory();
        ItemStack itemStack = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            int i1;
            ItemStack item = inventory.getItem(i);
            if (item.isEmpty()) continue;
            Item item1 = item.getItem();
            boolean inValidItems = false;
            for (Item validItem : stack) {
                if (validItem != item1) continue;
                inValidItems = true;
                break;
            }
            if (!inValidItems) continue;
            if (item.getCount() > item.getMaxStackSize() / 2) {
                i1 = item.getCount() / 2;
            } else {
                if (item.getCount() <= 24) continue;
                i1 = item.getCount() - 24;
            }
            item.shrink(i1);
            itemStack = new ItemStack(item1, i1);
            break;
        }
        if (!itemStack.isEmpty()) {
            BehaviorUtils.throwItem(villager, itemStack, entity.position());
        }
    }
}

