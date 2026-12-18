// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.Blocks;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import java.util.Map;

public class ShovelItem extends Item
{
    protected static final Map<Block, BlockState> FLATTENABLES;
    
    public ShovelItem(final ToolMaterial material, final float attackDamage, final float attackSpeed, final Properties properties) {
        super(properties.shovel(material, attackDamage, attackSpeed));
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (context.getClickedFace() == Direction.DOWN) {
            return InteractionResult.PASS;
        }
        final Player player = context.getPlayer();
        final BlockState blockState2 = ShovelItem.FLATTENABLES.get(blockState.getBlock());
        BlockState blockState3 = null;
        Runnable afterAction = null;
        if (blockState2 != null && level.getBlockState(clickedPos.above()).isAir()) {
            afterAction = (() -> level.playSound(player, clickedPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0f, 1.0f));
            blockState3 = blockState2;
        }
        else if (blockState.getBlock() instanceof CampfireBlock && blockState.getValue((Property<Boolean>)CampfireBlock.LIT)) {
            afterAction = (() -> {
                if (!level.isClientSide()) {
                    level.levelEvent(null, 1009, clickedPos, 0);
                }
                CampfireBlock.dowse(context.getPlayer(), level, clickedPos, blockState);
                return;
            });
            blockState3 = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CampfireBlock.LIT, false);
        }
        if (blockState3 != null) {
            if (!level.isClientSide()) {
                if (!CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), clickedPos, blockState3)) {
                    return InteractionResult.PASS;
                }
                afterAction.run();
                level.setBlock(clickedPos, blockState3, 11);
                level.gameEvent(GameEvent.BLOCK_CHANGE, clickedPos, GameEvent.Context.of(player, blockState3));
                if (player != null) {
                    context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    static {
        FLATTENABLES = Maps.newHashMap((Map<?, ?>)new ImmutableMap.Builder<Block, BlockState>().put(Blocks.GRASS_BLOCK, Blocks.DIRT_PATH.defaultBlockState()).put(Blocks.DIRT, Blocks.DIRT_PATH.defaultBlockState()).put(Blocks.PODZOL, Blocks.DIRT_PATH.defaultBlockState()).put(Blocks.COARSE_DIRT, Blocks.DIRT_PATH.defaultBlockState()).put(Blocks.MYCELIUM, Blocks.DIRT_PATH.defaultBlockState()).put(Blocks.ROOTED_DIRT, Blocks.DIRT_PATH.defaultBlockState()).build());
    }
}
