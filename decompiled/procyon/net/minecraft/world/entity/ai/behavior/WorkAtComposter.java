// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import java.util.List;

public class WorkAtComposter extends WorkAtPoi
{
    private static final List<Item> COMPOSTABLE_ITEMS;
    
    @Override
    protected void useWorkstation(final ServerLevel level, final Villager villager) {
        final Optional<GlobalPos> memory = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (!memory.isEmpty()) {
            final GlobalPos globalPos = memory.get();
            final BlockState blockState = level.getBlockState(globalPos.pos());
            if (blockState.is(Blocks.COMPOSTER)) {
                this.makeBread(level, villager);
                this.compostItems(level, villager, globalPos, blockState);
            }
        }
    }
    
    private void compostItems(final ServerLevel level, final Villager villager, final GlobalPos global, BlockState state) {
        final BlockPos blockPos = global.pos();
        if (state.getValue((Property<Integer>)ComposterBlock.LEVEL) == 8) {
            state = ComposterBlock.extractProduce(villager, state, level, blockPos);
        }
        int i = 20;
        final int i2 = 10;
        final int[] ints = new int[WorkAtComposter.COMPOSTABLE_ITEMS.size()];
        final SimpleContainer inventory = villager.getInventory();
        final int containerSize = inventory.getContainerSize();
        BlockState blockState = state;
        for (int i3 = containerSize - 1; i3 >= 0 && i > 0; --i3) {
            final ItemStack item = inventory.getItem(i3);
            final int index = WorkAtComposter.COMPOSTABLE_ITEMS.indexOf(item.getItem());
            if (index != -1) {
                final int count = item.getCount();
                final int i4 = ints[index] + count;
                ints[index] = i4;
                final int min = Math.min(Math.min(i4 - 10, i), count);
                if (min > 0) {
                    i -= min;
                    for (int i5 = 0; i5 < min; ++i5) {
                        blockState = ComposterBlock.insertItem(villager, blockState, level, item, blockPos);
                        if (blockState.getValue((Property<Integer>)ComposterBlock.LEVEL) == 7) {
                            this.spawnComposterFillEffects(level, state, blockPos, blockState);
                            return;
                        }
                    }
                }
            }
        }
        this.spawnComposterFillEffects(level, state, blockPos, blockState);
    }
    
    private void spawnComposterFillEffects(final ServerLevel level, final BlockState preState, final BlockPos pos, final BlockState postState) {
        level.levelEvent(1500, pos, (postState != preState) ? 1 : 0);
    }
    
    private void makeBread(final ServerLevel level, final Villager villager) {
        final SimpleContainer inventory = villager.getInventory();
        if (inventory.countItem(Items.BREAD) <= 36) {
            final int i = inventory.countItem(Items.WHEAT);
            final int i2 = 3;
            final int i3 = 3;
            final int min = Math.min(3, i / 3);
            if (min != 0) {
                final int i4 = min * 3;
                inventory.removeItemType(Items.WHEAT, i4);
                final ItemStack itemStack = inventory.addItem(new ItemStack(Items.BREAD, min));
                if (!itemStack.isEmpty()) {
                    villager.forceDrops = true;
                    villager.spawnAtLocation(level, itemStack, 0.5f);
                    villager.forceDrops = false;
                }
            }
        }
    }
    
    static {
        COMPOSTABLE_ITEMS = ImmutableList.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS);
    }
}
