// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.nbt;

import net.minecraft.advancements.criterion.NbtPredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContextArg;
import com.mojang.serialization.Codec;

public class ContextNbtProvider implements NbtProvider
{
    private static final Codec<LootContextArg<Tag>> GETTER_CODEC;
    public static final MapCodec<ContextNbtProvider> MAP_CODEC;
    public static final Codec<ContextNbtProvider> INLINE_CODEC;
    private final LootContextArg<Tag> source;
    
    private ContextNbtProvider(final LootContextArg<Tag> source) {
        this.source = source;
    }
    
    @Override
    public LootNbtProviderType getType() {
        return NbtProviders.CONTEXT;
    }
    
    @Override
    public Tag get(final LootContext lootContext) {
        return this.source.get(lootContext);
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }
    
    public static NbtProvider forContextEntity(final LootContext.EntityTarget entityTarget) {
        return new ContextNbtProvider(new EntitySource(entityTarget.contextParam()));
    }
    
    static {
        GETTER_CODEC = LootContextArg.createArgCodec(argCodecBuilder -> argCodecBuilder.anyBlockEntity(BlockEntitySource::new).anyEntity(EntitySource::new));
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ContextNbtProvider.GETTER_CODEC.fieldOf("target").forGetter(contextNbtProvider -> contextNbtProvider.source)).apply(instance, ContextNbtProvider::new));
        INLINE_CODEC = ContextNbtProvider.GETTER_CODEC.xmap((Function<? super LootContextArg<Tag>, ? extends ContextNbtProvider>)ContextNbtProvider::new, contextNbtProvider -> contextNbtProvider.source);
    }
    
    record BlockEntitySource(ContextKey<? extends BlockEntity> contextParam) implements LootContextArg.Getter<BlockEntity, Tag> {
        @Override
        public Tag get(final BlockEntity value) {
            return value.saveWithFullMetadata(value.getLevel().registryAccess());
        }
    }
    
    record EntitySource(ContextKey<? extends Entity> contextParam) implements LootContextArg.Getter<Entity, Tag> {
        @Override
        public Tag get(final Entity value) {
            return NbtPredicate.getEntityTagToCompare(value);
        }
    }
}
