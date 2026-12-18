// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import java.util.stream.Stream;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.Property;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;
import ca.spottedleaf.moonrise.patches.fluid.FluidFluidState;
import net.minecraft.world.level.block.state.StateHolder;

public final class FluidState extends StateHolder<Fluid, FluidState> implements FluidFluidState
{
    public static final Codec<FluidState> CODEC;
    public static final int AMOUNT_MAX = 9;
    public static final int AMOUNT_FULL = 8;
    protected final boolean isEmpty;
    private int amount;
    private boolean isSource;
    private float ownHeight;
    private boolean isRandomlyTicking;
    private BlockState legacyBlock;
    
    @Override
    public final void moonrise$initCaches() {
        this.amount = this.getType().getAmount(this);
        this.isSource = this.getType().isSource(this);
        this.ownHeight = this.getType().getOwnHeight(this);
        this.isRandomlyTicking = this.getType().isRandomlyTicking();
    }
    
    public FluidState(final Fluid owner, final Reference2ObjectArrayMap<Property<?>, Comparable<?>> values, final MapCodec<FluidState> propertiesCodec) {
        super(owner, values, propertiesCodec);
        this.isEmpty = owner.isEmpty();
    }
    
    public Fluid getType() {
        return (Fluid)super.owner;
    }
    
    public boolean isSource() {
        return this.isSource;
    }
    
    public boolean isSourceOfType(final Fluid fluid) {
        return this.isSource && super.owner == fluid;
    }
    
    public boolean isEmpty() {
        return this.isEmpty;
    }
    
    public float getHeight(final BlockGetter level, final BlockPos pos) {
        return this.getType().getHeight(this, level, pos);
    }
    
    public float getOwnHeight() {
        return this.ownHeight;
    }
    
    public int getAmount() {
        return this.amount;
    }
    
    public boolean shouldRenderBackwardUpFace(final BlockGetter level, final BlockPos pos) {
        for (int i = -1; i <= 1; ++i) {
            for (int i2 = -1; i2 <= 1; ++i2) {
                final BlockPos blockPos = pos.offset(i, 0, i2);
                final FluidState fluidState = level.getFluidState(blockPos);
                if (!fluidState.getType().isSame(this.getType()) && !level.getBlockState(blockPos).isSolidRender()) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
        this.getType().tick(level, pos, state, this);
    }
    
    public void animateTick(final Level level, final BlockPos pos, final RandomSource random) {
        this.getType().animateTick(level, pos, this, random);
    }
    
    public boolean isRandomlyTicking() {
        return this.isRandomlyTicking;
    }
    
    public void randomTick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.getType().randomTick(level, pos, this, random);
    }
    
    public Vec3 getFlow(final BlockGetter level, final BlockPos pos) {
        return this.getType().getFlow(level, pos, this);
    }
    
    public BlockState createLegacyBlock() {
        if (this.legacyBlock != null) {
            return this.legacyBlock;
        }
        return this.legacyBlock = this.getType().createLegacyBlock(this);
    }
    
    public ParticleOptions getDripParticle() {
        return this.getType().getDripParticle();
    }
    
    public boolean isWater() {
        return ((Fluid)super.owner).builtInRegistryHolder().isWater;
    }
    
    public boolean isLava() {
        return ((Fluid)super.owner).builtInRegistryHolder().isLava;
    }
    
    public boolean is(final TagKey<Fluid> tag) {
        final Fluid fluid = (Fluid)super.owner;
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) {
            return tag == FluidTags.WATER;
        }
        return (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) && tag == FluidTags.LAVA;
    }
    
    public boolean is(final HolderSet<Fluid> fluids) {
        return fluids.contains(this.getType().builtInRegistryHolder());
    }
    
    public boolean is(final Fluid fluid) {
        return this.getType() == fluid;
    }
    
    public float getExplosionResistance() {
        return this.getType().getExplosionResistance();
    }
    
    public boolean canBeReplacedWith(final BlockGetter level, final BlockPos pos, final Fluid fluid, final Direction direction) {
        return this.getType().canBeReplacedWith(this, level, pos, fluid, direction);
    }
    
    public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
        return this.getType().getShape(this, level, pos);
    }
    
    public AABB getAABB(final BlockGetter level, final BlockPos pos) {
        return this.getType().getAABB(this, level, pos);
    }
    
    public Holder<Fluid> holder() {
        return ((Fluid)super.owner).builtInRegistryHolder();
    }
    
    public Stream<TagKey<Fluid>> getTags() {
        return ((Fluid)super.owner).builtInRegistryHolder().tags();
    }
    
    public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        this.getType().entityInside(level, pos, entity, effectApplier);
    }
    
    static {
        CODEC = StateHolder.codec(BuiltInRegistries.FLUID.byNameCodec(), Fluid::defaultFluidState).stable();
    }
}
