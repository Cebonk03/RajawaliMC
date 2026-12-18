// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class WaterlilyBlock extends VegetationBlock
{
    public static final MapCodec<WaterlilyBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<WaterlilyBlock> codec() {
        return WaterlilyBlock.CODEC;
    }
    
    protected WaterlilyBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        super.entityInside(state, level, pos, entity, effectApplier, pastEdges);
        if (level instanceof ServerLevel && entity instanceof AbstractBoat) {
            if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.getFluidState().createLegacyBlock())) {
                return;
            }
            level.destroyBlock(new BlockPos(pos), true, entity);
        }
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return WaterlilyBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final FluidState fluidState = level.getFluidState(pos);
        final FluidState fluidState2 = level.getFluidState(pos.above());
        return (fluidState.getType() == Fluids.WATER || state.getBlock() instanceof IceBlock) && fluidState2.getType() == Fluids.EMPTY;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WaterlilyBlock::new);
        SHAPE = Block.column(14.0, 0.0, 1.5);
    }
}
