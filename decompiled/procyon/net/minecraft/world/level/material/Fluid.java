// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.IdMapper;

public abstract class Fluid
{
    public static final IdMapper<FluidState> FLUID_STATE_REGISTRY;
    protected final StateDefinition<Fluid, FluidState> stateDefinition;
    private FluidState defaultFluidState;
    private final Holder.Reference<Fluid> builtInRegistryHolder;
    
    protected Fluid() {
        this.builtInRegistryHolder = BuiltInRegistries.FLUID.createIntrusiveHolder(this);
        final StateDefinition.Builder<Fluid, FluidState> builder = new StateDefinition.Builder<Fluid, FluidState>(this);
        this.createFluidStateDefinition(builder);
        this.stateDefinition = builder.create(Fluid::defaultFluidState, FluidState::new);
        this.registerDefaultState(this.stateDefinition.any());
    }
    
    protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
    }
    
    public StateDefinition<Fluid, FluidState> getStateDefinition() {
        return this.stateDefinition;
    }
    
    protected final void registerDefaultState(final FluidState state) {
        this.defaultFluidState = state;
    }
    
    public final FluidState defaultFluidState() {
        return this.defaultFluidState;
    }
    
    public abstract Item getBucket();
    
    protected void animateTick(final Level level, final BlockPos pos, final FluidState state, final RandomSource random) {
    }
    
    protected void tick(final ServerLevel level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
    }
    
    protected void randomTick(final ServerLevel level, final BlockPos pos, final FluidState state, final RandomSource random) {
    }
    
    protected void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
    }
    
    protected ParticleOptions getDripParticle() {
        return null;
    }
    
    protected abstract boolean canBeReplacedWith(final FluidState p0, final BlockGetter p1, final BlockPos p2, final Fluid p3, final Direction p4);
    
    protected abstract Vec3 getFlow(final BlockGetter p0, final BlockPos p1, final FluidState p2);
    
    public abstract int getTickDelay(final LevelReader p0);
    
    protected boolean isRandomlyTicking() {
        return false;
    }
    
    protected boolean isEmpty() {
        return false;
    }
    
    protected abstract float getExplosionResistance();
    
    public abstract float getHeight(final FluidState p0, final BlockGetter p1, final BlockPos p2);
    
    public abstract float getOwnHeight(final FluidState p0);
    
    protected abstract BlockState createLegacyBlock(final FluidState p0);
    
    public abstract boolean isSource(final FluidState p0);
    
    public abstract int getAmount(final FluidState p0);
    
    public boolean isSame(final Fluid fluid) {
        return fluid == this;
    }
    
    @Deprecated
    public boolean is(final TagKey<Fluid> tag) {
        return this.builtInRegistryHolder.is(tag);
    }
    
    public abstract VoxelShape getShape(final FluidState p0, final BlockGetter p1, final BlockPos p2);
    
    public AABB getAABB(final FluidState state, final BlockGetter level, final BlockPos pos) {
        if (this.isEmpty()) {
            return null;
        }
        final float height = state.getHeight(level, pos);
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + height, pos.getZ() + 1.0);
    }
    
    public Optional<SoundEvent> getPickupSound() {
        return Optional.empty();
    }
    
    @Deprecated
    public Holder.Reference<Fluid> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
    
    static {
        FLUID_STATE_REGISTRY = new IdMapper<FluidState>();
    }
}
