// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.nbt;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

record StorageNbtProvider(Identifier id) implements NbtProvider {
    public static final MapCodec<StorageNbtProvider> CODEC;
    
    @Override
    public LootNbtProviderType getType() {
        return NbtProviders.STORAGE;
    }
    
    @Override
    public Tag get(final LootContext lootContext) {
        return lootContext.getLevel().getServer().getCommandStorage().get(this.id);
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("source").forGetter(StorageNbtProvider::id)).apply(instance, StorageNbtProvider::new));
    }
}
