// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.MenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;

public class SmithingTableBlock extends CraftingTableBlock
{
    public static final MapCodec<SmithingTableBlock> CODEC;
    private static final Component CONTAINER_TITLE;
    
    @Override
    public MapCodec<SmithingTableBlock> codec() {
        return SmithingTableBlock.CODEC;
    }
    
    protected SmithingTableBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return new SimpleMenuProvider((containerId, inventory, player) -> new SmithingMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)), SmithingTableBlock.CONTAINER_TITLE);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide() && player.openMenu(state.getMenuProvider(level, pos)).isPresent()) {
            player.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
        }
        return InteractionResult.SUCCESS;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SmithingTableBlock::new);
        CONTAINER_TITLE = Component.translatable("container.upgrade");
    }
}
