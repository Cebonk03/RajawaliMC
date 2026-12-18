// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.util.CraftDimensionUtil;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.HolderSet;
import java.util.Optional;

record LocationPredicate(Optional<PositionPredicate> position, Optional<HolderSet<Biome>> biomes, Optional<HolderSet<Structure>> structures, Optional<ResourceKey<Level>> dimension, Optional<Boolean> smokey, Optional<LightPredicate> light, Optional<BlockPredicate> block, Optional<FluidPredicate> fluid, Optional<Boolean> canSeeSky) {
    public static final Codec<LocationPredicate> CODEC;
    
    public boolean matches(final ServerLevel level, final double x, final double y, final double z) {
        if (this.position.isPresent() && !this.position.get().matches(x, y, z)) {
            return false;
        }
        if (this.dimension.isPresent() && this.dimension.get() != (GlobalConfiguration.get().misc.strictAdvancementDimensionCheck ? level.dimension() : CraftDimensionUtil.getMainDimensionKey(level))) {
            return false;
        }
        final BlockPos blockPos = BlockPos.containing(x, y, z);
        final boolean isLoaded = level.isLoaded(blockPos);
        return (!this.biomes.isPresent() || (isLoaded && this.biomes.get().contains(level.getBiome(blockPos)))) && (!this.structures.isPresent() || (isLoaded && level.structureManager().getStructureWithPieceAt(blockPos, this.structures.get()).isValid())) && (!this.smokey.isPresent() || (isLoaded && this.smokey.get() == CampfireBlock.isSmokeyPos(level, blockPos))) && (!this.light.isPresent() || this.light.get().matches(level, blockPos)) && (!this.block.isPresent() || this.block.get().matches(level, blockPos)) && (!this.fluid.isPresent() || this.fluid.get().matches(level, blockPos)) && (!this.canSeeSky.isPresent() || this.canSeeSky.get() == level.canSeeSky(blockPos));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(PositionPredicate.CODEC.optionalFieldOf("position").forGetter(LocationPredicate::position), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BIOME).optionalFieldOf("biomes").forGetter(LocationPredicate::biomes), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE).optionalFieldOf("structures").forGetter(LocationPredicate::structures), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.DIMENSION).optionalFieldOf("dimension").forGetter(LocationPredicate::dimension), Codec.BOOL.optionalFieldOf("smokey").forGetter(LocationPredicate::smokey), LightPredicate.CODEC.optionalFieldOf("light").forGetter(LocationPredicate::light), BlockPredicate.CODEC.optionalFieldOf("block").forGetter(LocationPredicate::block), FluidPredicate.CODEC.optionalFieldOf("fluid").forGetter(LocationPredicate::fluid), Codec.BOOL.optionalFieldOf("can_see_sky").forGetter(LocationPredicate::canSeeSky)).apply(instance, LocationPredicate::new));
    }
    
    public static class Builder
    {
        private MinMaxBounds.Doubles x;
        private MinMaxBounds.Doubles y;
        private MinMaxBounds.Doubles z;
        private Optional<HolderSet<Biome>> biomes;
        private Optional<HolderSet<Structure>> structures;
        private Optional<ResourceKey<Level>> dimension;
        private Optional<Boolean> smokey;
        private Optional<LightPredicate> light;
        private Optional<BlockPredicate> block;
        private Optional<FluidPredicate> fluid;
        private Optional<Boolean> canSeeSky;
        
        public Builder() {
            this.x = MinMaxBounds.Doubles.ANY;
            this.y = MinMaxBounds.Doubles.ANY;
            this.z = MinMaxBounds.Doubles.ANY;
            this.biomes = Optional.empty();
            this.structures = Optional.empty();
            this.dimension = Optional.empty();
            this.smokey = Optional.empty();
            this.light = Optional.empty();
            this.block = Optional.empty();
            this.fluid = Optional.empty();
            this.canSeeSky = Optional.empty();
        }
        
        public static Builder location() {
            return new Builder();
        }
        
        public static Builder inBiome(final Holder<Biome> biome) {
            return location().setBiomes((HolderSet<Biome>)HolderSet.direct(biome));
        }
        
        public static Builder inDimension(final ResourceKey<Level> dimension) {
            return location().setDimension(dimension);
        }
        
        public static Builder inStructure(final Holder<Structure> structure) {
            return location().setStructures((HolderSet<Structure>)HolderSet.direct(structure));
        }
        
        public static Builder atYLocation(final MinMaxBounds.Doubles y) {
            return location().setY(y);
        }
        
        public Builder setX(final MinMaxBounds.Doubles x) {
            this.x = x;
            return this;
        }
        
        public Builder setY(final MinMaxBounds.Doubles y) {
            this.y = y;
            return this;
        }
        
        public Builder setZ(final MinMaxBounds.Doubles z) {
            this.z = z;
            return this;
        }
        
        public Builder setBiomes(final HolderSet<Biome> biomes) {
            this.biomes = Optional.of(biomes);
            return this;
        }
        
        public Builder setStructures(final HolderSet<Structure> structures) {
            this.structures = Optional.of(structures);
            return this;
        }
        
        public Builder setDimension(final ResourceKey<Level> dimension) {
            this.dimension = Optional.of(dimension);
            return this;
        }
        
        public Builder setLight(final LightPredicate.Builder light) {
            this.light = Optional.of(light.build());
            return this;
        }
        
        public Builder setBlock(final BlockPredicate.Builder block) {
            this.block = Optional.of(block.build());
            return this;
        }
        
        public Builder setFluid(final FluidPredicate.Builder fluid) {
            this.fluid = Optional.of(fluid.build());
            return this;
        }
        
        public Builder setSmokey(final boolean smokey) {
            this.smokey = Optional.of(smokey);
            return this;
        }
        
        public Builder setCanSeeSky(final boolean canSeeSky) {
            this.canSeeSky = Optional.of(canSeeSky);
            return this;
        }
        
        public LocationPredicate build() {
            final Optional<PositionPredicate> optional = PositionPredicate.of(this.x, this.y, this.z);
            return new LocationPredicate(optional, this.biomes, this.structures, this.dimension, this.smokey, this.light, this.block, this.fluid, this.canSeeSky);
        }
    }
    
    record PositionPredicate(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z) {
        public static final Codec<PositionPredicate> CODEC;
        
        static Optional<PositionPredicate> of(final MinMaxBounds.Doubles x, final MinMaxBounds.Doubles y, final MinMaxBounds.Doubles z) {
            return (x.isAny() && y.isAny() && z.isAny()) ? Optional.empty() : Optional.of(new PositionPredicate(x, y, z));
        }
        
        public boolean matches(final double x, final double y, final double z) {
            return this.x.matches(x) && this.y.matches(y) && this.z.matches(z);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Doubles.CODEC.optionalFieldOf("x", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::x), MinMaxBounds.Doubles.CODEC.optionalFieldOf("y", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::y), MinMaxBounds.Doubles.CODEC.optionalFieldOf("z", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::z)).apply(instance, PositionPredicate::new));
        }
    }
}
