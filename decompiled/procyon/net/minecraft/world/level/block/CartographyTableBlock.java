// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.MenuProvider;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;

public class CartographyTableBlock extends Block
{
    public static final MapCodec<CartographyTableBlock> CODEC;
    private static final Component CONTAINER_TITLE;
    
    public MapCodec<CartographyTableBlock> codec() {
        return CartographyTableBlock.CODEC;
    }
    
    protected CartographyTableBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide() && player.openMenu(state.getMenuProvider(level, pos)).isPresent()) {
            player.awardStat(Stats.INTERACT_WITH_CARTOGRAPHY_TABLE);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return new SimpleMenuProvider((containerId, inventory, player) -> new CartographyTableMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)), CartographyTableBlock.CONTAINER_TITLE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CartographyTableBlock::new);
        CONTAINER_TITLE = Component.translatable("container.cartography_table");
    }
}
