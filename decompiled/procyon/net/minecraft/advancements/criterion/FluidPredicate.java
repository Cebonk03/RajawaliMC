// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.Holder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.HolderSet;
import java.util.Optional;

record FluidPredicate(Optional<HolderSet<Fluid>> fluids, Optional<StatePropertiesPredicate> properties) {
    public static final Codec<FluidPredicate> CODEC;
    
    public boolean matches(final ServerLevel level, final BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        final FluidState fluidState = level.getFluidState(pos);
        return (!this.fluids.isPresent() || fluidState.is(this.fluids.get())) && (!this.properties.isPresent() || this.properties.get().matches(fluidState));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.FLUID).optionalFieldOf("fluids").forGetter(FluidPredicate::fluids), StatePropertiesPredicate.CODEC.optionalFieldOf("state").forGetter(FluidPredicate::properties)).apply(instance, FluidPredicate::new));
    }
    
    public static class Builder
    {
        private Optional<HolderSet<Fluid>> fluids;
        private Optional<StatePropertiesPredicate> properties;
        
        private Builder() {
            this.fluids = Optional.empty();
            this.properties = Optional.empty();
        }
        
        public static Builder fluid() {
            return new Builder();
        }
        
        public Builder of(final Fluid fluid) {
            this.fluids = Optional.of((HolderSet<Fluid>)HolderSet.direct(fluid.builtInRegistryHolder()));
            return this;
        }
        
        public Builder of(final HolderSet<Fluid> fluids) {
            this.fluids = Optional.of(fluids);
            return this;
        }
        
        public Builder setProperties(final StatePropertiesPredicate properties) {
            this.properties = Optional.of(properties);
            return this;
        }
        
        public FluidPredicate build() {
            return new FluidPredicate(this.fluids, this.properties);
        }
    }
}
