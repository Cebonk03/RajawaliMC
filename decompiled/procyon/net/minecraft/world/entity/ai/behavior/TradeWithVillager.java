// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import java.util.Arrays;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.npc.villager.Villager;

public class TradeWithVillager extends Behavior<Villager>
{
    private static final Item[] WHEAT_SINGLETON_ARRAY;
    private Item[] trades;
    
    public TradeWithVillager() {
        super(ImmutableMap.of(MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        this.trades = null;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        return BehaviorUtils.targetIsValid(owner.getBrain(), MemoryModuleType.INTERACTION_TARGET, EntityType.VILLAGER);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        final Villager villager = entity.getBrain().getMemory((MemoryModuleType<Villager>)MemoryModuleType.INTERACTION_TARGET).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(entity, villager, 0.5f, 2);
        this.trades = figureOutWhatIAmWillingToTrade(entity, villager);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        final Villager villager = owner.getBrain().getMemory((MemoryModuleType<Villager>)MemoryModuleType.INTERACTION_TARGET).get();
        if (owner.distanceToSqr(villager) <= 5.0) {
            BehaviorUtils.lockGazeAndWalkToEachOther(owner, villager, 0.5f, 2);
            owner.gossip(level, villager, gameTime);
            final boolean isFarmer = owner.getVillagerData().profession().is(VillagerProfession.FARMER);
            if (owner.hasExcessFood() && (isFarmer || villager.wantsMoreFood())) {
                throwHalfStack(owner, Villager.FOOD_POINTS_KEY_ARRAY, villager);
            }
            if (isFarmer && owner.getInventory().countItem(Items.WHEAT) > Items.WHEAT.getDefaultMaxStackSize() / 2) {
                throwHalfStack(owner, TradeWithVillager.WHEAT_SINGLETON_ARRAY, villager);
            }
            if (this.trades != null && owner.getInventory().hasAnyOf(this.trades)) {
                throwHalfStack(owner, this.trades, villager);
            }
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
    }
    
    private static Item[] figureOutWhatIAmWillingToTrade(final Villager villager, final Villager other) {
        final Item[] immutableSet = other.getVillagerData().profession().value().requestedItems();
        if (immutableSet == null) {
            return null;
        }
        final Item[] immutableSet2 = villager.getVillagerData().profession().value().requestedItems();
        if (immutableSet2 == null) {
            return immutableSet;
        }
        if (immutableSet == immutableSet2) {
            return null;
        }
        final Item[] willingToTrade = new Item[immutableSet.length];
        int willingToTradeSize = 0;
        final Item[] array = immutableSet;
        final int length = array.length;
        int i = 0;
    Label_0078:
        while (i < length) {
            final Item item = array[i];
            while (true) {
                for (final Item item2 : immutableSet2) {
                    if (item == item2) {
                        ++i;
                        continue Label_0078;
                    }
                }
                willingToTrade[willingToTradeSize] = item;
                ++willingToTradeSize;
                continue;
            }
        }
        return Arrays.copyOf(willingToTrade, willingToTradeSize);
    }
    
    private static void throwHalfStack(final Villager villager, final Item[] stack, final LivingEntity entity) {
        final SimpleContainer inventory = villager.getInventory();
        ItemStack itemStack = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            final ItemStack item = inventory.getItem(i);
            if (!item.isEmpty()) {
                final Item item2 = item.getItem();
                boolean inValidItems = false;
                for (final Item validItem : stack) {
                    if (validItem == item2) {
                        inValidItems = true;
                        break;
                    }
                }
                if (inValidItems) {
                    int i2;
                    if (item.getCount() > item.getMaxStackSize() / 2) {
                        i2 = item.getCount() / 2;
                    }
                    else {
                        if (item.getCount() <= 24) {
                            continue;
                        }
                        i2 = item.getCount() - 24;
                    }
                    item.shrink(i2);
                    itemStack = new ItemStack(item2, i2);
                    break;
                }
            }
        }
        if (!itemStack.isEmpty()) {
            BehaviorUtils.throwItem(villager, itemStack, entity.position());
        }
    }
    
    static {
        WHEAT_SINGLETON_ARRAY = new Item[] { Items.WHEAT };
    }
}
