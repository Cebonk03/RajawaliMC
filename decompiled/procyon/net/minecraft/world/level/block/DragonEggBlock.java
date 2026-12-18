// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.pathfinder.PathComputationType;
import org.bukkit.block.Block;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import org.bukkit.event.block.BlockFromToEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class DragonEggBlock extends FallingBlock
{
    public static final MapCodec<DragonEggBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<DragonEggBlock> codec() {
        return DragonEggBlock.CODEC;
    }
    
    public DragonEggBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return DragonEggBlock.SHAPE;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        this.teleport(state, level, pos);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        this.teleport(state, level, pos);
    }
    
    private void teleport(final BlockState state, final Level level, final BlockPos pos) {
        final WorldBorder worldBorder = level.getWorldBorder();
        int i = 0;
        while (i < 1000) {
            BlockPos blockPos = pos.offset(level.random.nextInt(16) - level.random.nextInt(16), level.random.nextInt(8) - level.random.nextInt(8), level.random.nextInt(16) - level.random.nextInt(16));
            if (level.getBlockState(blockPos).isAir() && worldBorder.isWithinBounds(blockPos) && !level.isOutsideBuildHeight(blockPos)) {
                final org.bukkit.block.Block from = CraftBlock.at(level, pos);
                final org.bukkit.block.Block to = CraftBlock.at(level, blockPos);
                final BlockFromToEvent event = new BlockFromToEvent(from, to);
                if (!event.callEvent()) {
                    return;
                }
                blockPos = new BlockPos(event.getToBlock().getX(), event.getToBlock().getY(), event.getToBlock().getZ());
                if (level.isClientSide()) {
                    for (int i2 = 0; i2 < 128; ++i2) {
                        final double randomDouble = level.random.nextDouble();
                        final float f = (level.random.nextFloat() - 0.5f) * 0.2f;
                        final float f2 = (level.random.nextFloat() - 0.5f) * 0.2f;
                        final float f3 = (level.random.nextFloat() - 0.5f) * 0.2f;
                        final double d = Mth.lerp(randomDouble, blockPos.getX(), pos.getX()) + (level.random.nextDouble() - 0.5) + 0.5;
                        final double d2 = Mth.lerp(randomDouble, blockPos.getY(), pos.getY()) + level.random.nextDouble() - 0.5;
                        final double d3 = Mth.lerp(randomDouble, blockPos.getZ(), pos.getZ()) + (level.random.nextDouble() - 0.5) + 0.5;
                        level.addParticle(ParticleTypes.PORTAL, d, d2, d3, f, f2, f3);
                    }
                }
                else {
                    level.setBlock(blockPos, state, 2);
                    level.removeBlock(pos, false);
                }
            }
            else {
                ++i;
            }
        }
    }
    
    @Override
    protected int getDelayAfterPlace() {
        return 5;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    public int getDustColor(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return -16777216;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DragonEggBlock::new);
        SHAPE = Block.column(14.0, 0.0, 16.0);
    }
}
