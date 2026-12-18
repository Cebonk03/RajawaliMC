// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.PackOutput;

public abstract class KeyTagProvider<T> extends TagsProvider<T>
{
    protected KeyTagProvider(final PackOutput output, final ResourceKey<? extends Registry<T>> registryKey, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, registryKey, lookupProvider);
    }
    
    protected TagAppender<ResourceKey<T>, T> tag(final TagKey<T> key) {
        final TagBuilder rawBuilder = this.getOrCreateRawBuilder(key);
        return TagAppender.forBuilder(rawBuilder);
    }
}
