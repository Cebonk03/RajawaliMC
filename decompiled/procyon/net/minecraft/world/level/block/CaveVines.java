// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.ToIntFunction;
import java.util.Iterator;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CaveVines
{
    public static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    
    default InteractionResult use(final Entity entity, final BlockState state, final Level level, final BlockPos pos) {
        if (state.getValue((Property<Boolean>)CaveVines.BERRIES)) {
            if (level instanceof final ServerLevel serverLevel) {
                if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CaveVines.BERRIES, false))) {
                    return InteractionResult.SUCCESS;
                }
                final List<ItemStack> drops = new ArrayList<ItemStack>();
                org.bukkit.inventory.ItemStack itemStack = null;
                Block.dropFromBlockInteractLootTable(serverLevel, BuiltInLootTables.HARVEST_CAVE_VINE, state, level.getBlockEntity(pos), null, entity, (serverLevel1, itemStack) -> drops.add(itemStack));
                if (entity instanceof final Player player) {
                    final PlayerHarvestBlockEvent event = CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, player, InteractionHand.MAIN_HAND, drops);
                    if (event.isCancelled()) {
                        return InteractionResult.SUCCESS;
                    }
                    final Iterator<org.bukkit.inventory.ItemStack> iterator = event.getItemsHarvested().iterator();
                    while (iterator.hasNext()) {
                        itemStack = iterator.next();
                        Block.popResource(level, pos, CraftItemStack.asNMSCopy(itemStack));
                    }
                }
                else {
                    for (final ItemStack itemStack2 : drops) {
                        Block.popResource(level, pos, itemStack2);
                    }
                }
                final float f = Mth.randomBetween(serverLevel.random, 0.8f, 1.2f);
                serverLevel.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0f, f);
                final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CaveVines.BERRIES, false);
                serverLevel.setBlock(pos, blockState, 2);
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    default boolean hasGlowBerries(final BlockState state) {
        return state.hasProperty(CaveVines.BERRIES) && state.getValue((Property<Boolean>)CaveVines.BERRIES);
    }
    
    default ToIntFunction<BlockState> emission(final int berries) {
        return state -> state.getValue((Property<Boolean>)BlockStateProperties.BERRIES) ? berries : 0;
    }
}
