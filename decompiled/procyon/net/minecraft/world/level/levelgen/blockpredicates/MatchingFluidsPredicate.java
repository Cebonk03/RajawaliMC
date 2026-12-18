// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.HolderSet;

class MatchingFluidsPredicate extends StateTestingPredicate
{
    private final HolderSet<Fluid> fluids;
    public static final MapCodec<MatchingFluidsPredicate> CODEC;
    
    public MatchingFluidsPredicate(final Vec3i offset, final HolderSet<Fluid> fluids) {
        super(offset);
        this.fluids = fluids;
    }
    
    @Override
    protected boolean test(final BlockState state) {
        return state.getFluidState().is(this.fluids);
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_FLUIDS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> StateTestingPredicate.stateTestingCodec((RecordCodecBuilder.Instance<StateTestingPredicate>)instance).and((App<RecordCodecBuilder.Mu<StateTestingPredicate>, HolderSet<Object>>)RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.FLUID).fieldOf("fluids").forGetter(matchingFluidsPredicate -> matchingFluidsPredicate.fluids)).apply(instance, MatchingFluidsPredicate::new));
    }
}
