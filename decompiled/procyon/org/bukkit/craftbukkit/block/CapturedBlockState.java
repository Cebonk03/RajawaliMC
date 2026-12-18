// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;

@Deprecated(forRemoval = true)
public final class CapturedBlockState extends CraftBlockState
{
    private final boolean treeBlock;
    
    public CapturedBlockState(final Block block, @net.minecraft.world.level.block.Block.UpdateFlags final int capturedFlags, final boolean treeBlock) {
        super(block, capturedFlags);
        this.treeBlock = treeBlock;
    }
    
    private CapturedBlockState(final CapturedBlockState state, final Location location) {
        super(state, location);
        this.treeBlock = state.treeBlock;
    }
    
    @Override
    public boolean update(final boolean force, final boolean applyPhysics) {
        final boolean result = super.update(force, applyPhysics);
        if (result) {
            this.addBees();
        }
        return result;
    }
    
    @Override
    public boolean place(@net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        final boolean result = super.place(flags);
        this.addBees();
        return result;
    }
    
    private void addBees() {
        if (this.treeBlock && this.getType() == Material.BEE_NEST) {
            final WorldGenLevel worldGenLevel = super.world.getHandle();
            final BlockPos pos = this.getPosition();
            final RandomSource randomSource = worldGenLevel.getRandom();
            worldGenLevel.getBlockEntity(pos, BlockEntityType.BEEHIVE).ifPresent(beehiveBlockEntity -> {
                for (int i1 = 2 + randomSource.nextInt(2), i2 = 0; i2 < i1; ++i2) {
                    beehiveBlockEntity.storeBee(BeehiveBlockEntity.Occupant.create(randomSource.nextInt(599)));
                }
            });
        }
    }
    
    @Override
    public CapturedBlockState copy() {
        return new CapturedBlockState(this, null);
    }
    
    @Override
    public CapturedBlockState copy(final Location location) {
        return new CapturedBlockState(this, location);
    }
    
    public static CapturedBlockState getTreeBlockState(final Level world, final BlockPos pos, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        return new CapturedBlockState(CraftBlock.at(world, pos), flags, true);
    }
}
