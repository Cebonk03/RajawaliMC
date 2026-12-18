// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import java.util.Map;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.Event;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

public class StandingAndWallBlockItem extends BlockItem
{
    public final Block wallBlock;
    private final Direction attachmentDirection;
    
    public StandingAndWallBlockItem(final Block block, final Block wallBlock, final Direction attachmentDirection, final Properties properties) {
        super(block, properties);
        this.wallBlock = wallBlock;
        this.attachmentDirection = attachmentDirection;
    }
    
    protected boolean canPlace(final LevelReader level, final BlockState state, final BlockPos pos) {
        return state.canSurvive(level, pos);
    }
    
    @Override
    protected BlockState getPlacementState(final BlockPlaceContext context) {
        final BlockState stateForPlacement = this.wallBlock.getStateForPlacement(context);
        BlockState blockState = null;
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction != this.attachmentDirection.getOpposite()) {
                final BlockState blockState2 = (direction == this.attachmentDirection) ? this.getBlock().getStateForPlacement(context) : stateForPlacement;
                if (blockState2 != null && this.canPlace(level, blockState2, clickedPos)) {
                    blockState = blockState2;
                    break;
                }
            }
        }
        if (blockState != null) {
            final boolean defaultReturn = level.isUnobstructed(blockState, clickedPos, CollisionContext.empty());
            final Player player2 = context.getPlayer();
            org.bukkit.entity.Player bukkitEntity;
            if (player2 instanceof final ServerPlayer serverPlayer) {
                bukkitEntity = serverPlayer.getBukkitEntity();
            }
            else {
                bukkitEntity = null;
            }
            final org.bukkit.entity.Player player = bukkitEntity;
            final BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(context.getLevel(), clickedPos), player, CraftBlockData.fromData(blockState), defaultReturn, CraftEquipmentSlot.getHand(context.getHand()));
            context.getLevel().getCraftServer().getPluginManager().callEvent(event);
            return event.isBuildable() ? blockState : null;
        }
        return null;
    }
    
    @Override
    public void registerBlocks(final Map<Block, Item> blockToItemMap, final Item item) {
        super.registerBlocks(blockToItemMap, item);
        blockToItemMap.put(this.wallBlock, item);
    }
}
