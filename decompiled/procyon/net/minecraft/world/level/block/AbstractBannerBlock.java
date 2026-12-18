// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.DyeColor;

public abstract class AbstractBannerBlock extends BaseEntityBlock
{
    private final DyeColor color;
    
    protected AbstractBannerBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
    }
    
    @Override
    protected abstract MapCodec<? extends AbstractBannerBlock> codec();
    
    @Override
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new BannerBlockEntity(pos, state, this.color);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        ItemStack itemStack;
        if (blockEntity instanceof final BannerBlockEntity bannerBlockEntity) {
            itemStack = bannerBlockEntity.getItem();
        }
        else {
            itemStack = super.getCloneItemStack(level, pos, state, includeData);
        }
        return itemStack;
    }
    
    public DyeColor getColor() {
        return this.color;
    }
}
