// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.tags.FluidTags;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;

public class ClipContext
{
    private final Vec3 from;
    private final Vec3 to;
    private final Block block;
    public final Fluid fluid;
    private final CollisionContext collisionContext;
    
    public ClipContext(final Vec3 from, final Vec3 to, final Block block, final Fluid fluid, final Entity entity) {
        this(from, to, block, fluid, (entity == null) ? CollisionContext.empty() : CollisionContext.of(entity));
    }
    
    public ClipContext(final Vec3 from, final Vec3 to, final Block block, final Fluid fluid, final CollisionContext collisionContext) {
        this.from = from;
        this.to = to;
        this.block = block;
        this.fluid = fluid;
        this.collisionContext = collisionContext;
    }
    
    public Vec3 getTo() {
        return this.to;
    }
    
    public Vec3 getFrom() {
        return this.from;
    }
    
    public VoxelShape getBlockShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return this.block.get(state, level, pos, this.collisionContext);
    }
    
    public VoxelShape getFluidShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
        return this.fluid.canPick(state) ? state.getShape(level, pos) : Shapes.empty();
    }
    
    public enum Block implements ShapeGetter
    {
        COLLIDER(BlockBehaviour.BlockStateBase::getCollisionShape), 
        OUTLINE(BlockBehaviour.BlockStateBase::getShape), 
        VISUAL(BlockBehaviour.BlockStateBase::getVisualShape), 
        FALLDAMAGE_RESETTING((state, level, pos, collisionContext) -> {
            if (state.is(BlockTags.FALL_DAMAGE_RESETTING)) {
                return Shapes.block();
            }
            else {
                if (collisionContext instanceof final EntityCollisionContext entityCollisionContext) {
                    if (entityCollisionContext.getEntity() != null && entityCollisionContext.getEntity().getType() == EntityType.PLAYER) {
                        if (state.is(Blocks.END_GATEWAY) || state.is(Blocks.END_PORTAL)) {
                            return Shapes.block();
                        }
                        else if (level instanceof final ServerLevel serverLevel) {
                            if (state.is(Blocks.NETHER_PORTAL) && serverLevel.getGameRules().get(GameRules.PLAYERS_NETHER_PORTAL_DEFAULT_DELAY) == 0) {
                                return Shapes.block();
                            }
                        }
                    }
                }
                return Shapes.empty();
            }
        });
        
        private final ShapeGetter shapeGetter;
        
        private Block(final ShapeGetter shapeGetter) {
            this.shapeGetter = shapeGetter;
        }
        
        @Override
        public VoxelShape get(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext collisionContext) {
            return this.shapeGetter.get(state, level, pos, collisionContext);
        }
    }
    
    public enum Fluid
    {
        NONE(fluid -> false), 
        SOURCE_ONLY(FluidState::isSource), 
        ANY(fluid -> !fluid.isEmpty()), 
        WATER(fluid -> fluid.is(FluidTags.WATER));
        
        private final Predicate<FluidState> canPick;
        
        private Fluid(final Predicate<FluidState> canPick) {
            this.canPick = canPick;
        }
        
        public boolean canPick(final FluidState state) {
            return this.canPick.test(state);
        }
    }
    
    public interface ShapeGetter
    {
        VoxelShape get(final BlockState p0, final BlockGetter p1, final BlockPos p2, final CollisionContext p3);
    }
}
