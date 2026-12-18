// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import java.util.function.Function;
import java.util.Collection;
import java.util.Arrays;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.nbt.Tag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.Optional;

record BlockPredicate(Optional<HolderSet<Block>> blocks, Optional<StatePropertiesPredicate> properties, Optional<NbtPredicate> nbt, DataComponentMatchers components) {
    public static final Codec<BlockPredicate> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockPredicate> STREAM_CODEC;
    
    public boolean matches(final ServerLevel level, final BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        if (!this.matchesState(level.getBlockState(pos))) {
            return false;
        }
        if (this.nbt.isPresent() || !this.components.isEmpty()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (this.nbt.isPresent() && !matchesBlockEntity(level, blockEntity, this.nbt.get())) {
                return false;
            }
            if (!this.components.isEmpty() && !matchesComponents(blockEntity, this.components)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean matches(final BlockInWorld block) {
        return this.matchesState(block.getState()) && (!this.nbt.isPresent() || matchesBlockEntity(block.getLevel(), block.getEntity(), this.nbt.get()));
    }
    
    private boolean matchesState(final BlockState state) {
        return (!this.blocks.isPresent() || state.is(this.blocks.get())) && (!this.properties.isPresent() || this.properties.get().matches(state));
    }
    
    private static boolean matchesBlockEntity(final LevelReader level, final BlockEntity blockEntity, final NbtPredicate nbtPredicate) {
        return blockEntity != null && nbtPredicate.matches(blockEntity.saveWithFullMetadata(level.registryAccess()));
    }
    
    private static boolean matchesComponents(final BlockEntity entity, final DataComponentMatchers components) {
        return entity != null && components.test(entity.collectComponents());
    }
    
    public boolean requiresNbt() {
        return this.nbt.isPresent();
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).optionalFieldOf("blocks").forGetter(BlockPredicate::blocks), StatePropertiesPredicate.CODEC.optionalFieldOf("state").forGetter(BlockPredicate::properties), NbtPredicate.CODEC.optionalFieldOf("nbt").forGetter(BlockPredicate::nbt), DataComponentMatchers.CODEC.forGetter(BlockPredicate::components)).apply(instance, BlockPredicate::new));
        STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, HolderSet<Object>>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.BLOCK)), BlockPredicate::blocks, ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, StatePropertiesPredicate>)StatePropertiesPredicate.STREAM_CODEC), BlockPredicate::properties, ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, NbtPredicate>)NbtPredicate.STREAM_CODEC), BlockPredicate::nbt, (StreamCodec<? super RegistryFriendlyByteBuf, DataComponentMatchers>)DataComponentMatchers.STREAM_CODEC, BlockPredicate::components, BlockPredicate::new);
    }
    
    public static class Builder
    {
        private Optional<HolderSet<Block>> blocks;
        private Optional<StatePropertiesPredicate> properties;
        private Optional<NbtPredicate> nbt;
        private DataComponentMatchers components;
        
        private Builder() {
            this.blocks = Optional.empty();
            this.properties = Optional.empty();
            this.nbt = Optional.empty();
            this.components = DataComponentMatchers.ANY;
        }
        
        public static Builder block() {
            return new Builder();
        }
        
        public Builder of(final HolderGetter<Block> blockRegistry, final Block... blocks) {
            return this.of(blockRegistry, Arrays.asList(blocks));
        }
        
        public Builder of(final HolderGetter<Block> blockRegistry, final Collection<Block> blocks) {
            this.blocks = Optional.of((HolderSet<Block>)HolderSet.direct((Function<Block, Holder<Object>>)Block::builtInRegistryHolder, blocks));
            return this;
        }
        
        public Builder of(final HolderGetter<Block> blockRegistry, final TagKey<Block> blockTag) {
            this.blocks = (Optional<HolderSet<Block>>)Optional.of(blockRegistry.getOrThrow(blockTag));
            return this;
        }
        
        public Builder hasNbt(final CompoundTag nbt) {
            this.nbt = Optional.of(new NbtPredicate(nbt));
            return this;
        }
        
        public Builder setProperties(final StatePropertiesPredicate.Builder properties) {
            this.properties = properties.build();
            return this;
        }
        
        public Builder components(final DataComponentMatchers components) {
            this.components = components;
            return this;
        }
        
        public BlockPredicate build() {
            return new BlockPredicate(this.blocks, this.properties, this.nbt, this.components);
        }
    }
}
