// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;

public abstract class IntrinsicHolderTagsProvider<T> extends TagsProvider<T>
{
    private final Function<T, ResourceKey<T>> keyExtractor;
    
    public IntrinsicHolderTagsProvider(final PackOutput output, final ResourceKey<? extends Registry<T>> registryKey, final CompletableFuture<HolderLookup.Provider> lookupProvider, final Function<T, ResourceKey<T>> keyExtractor) {
        super(output, registryKey, lookupProvider);
        this.keyExtractor = keyExtractor;
    }
    
    public IntrinsicHolderTagsProvider(final PackOutput output, final ResourceKey<? extends Registry<T>> registryKey, final CompletableFuture<HolderLookup.Provider> lookupProvider, final CompletableFuture<TagLookup<T>> parentProvider, final Function<T, ResourceKey<T>> keyExtractor) {
        super(output, registryKey, lookupProvider, parentProvider);
        this.keyExtractor = keyExtractor;
    }
    
    protected TagAppender<T, T> tag(final TagKey<T> key) {
        final TagBuilder rawBuilder = this.getOrCreateRawBuilder(key);
        return (TagAppender<T, T>)TagAppender.forBuilder(rawBuilder).map((Function<Object, ResourceKey<Object>>)this.keyExtractor);
    }
}
