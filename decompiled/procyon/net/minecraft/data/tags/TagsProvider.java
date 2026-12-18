// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import java.util.Optional;
import java.nio.file.Path;
import net.minecraft.tags.TagEntry;
import java.util.List;
import net.minecraft.tags.TagFile;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Objects;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletionStage;
import net.minecraft.util.Util;
import net.minecraft.data.CachedOutput;
import com.google.common.collect.Maps;
import net.minecraft.tags.TagBuilder;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public abstract class TagsProvider<T> implements DataProvider
{
    protected final PackOutput.PathProvider pathProvider;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;
    private final CompletableFuture<Void> contentsDone;
    private final CompletableFuture<TagLookup<T>> parentProvider;
    protected final ResourceKey<? extends Registry<T>> registryKey;
    private final Map<Identifier, TagBuilder> builders;
    
    protected TagsProvider(final PackOutput output, final ResourceKey<? extends Registry<T>> registryKey, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this(output, registryKey, lookupProvider, CompletableFuture.completedFuture(TagLookup.empty()));
    }
    
    protected TagsProvider(final PackOutput output, final ResourceKey<? extends Registry<T>> registryKey, final CompletableFuture<HolderLookup.Provider> lookupProvider, final CompletableFuture<TagLookup<T>> parentProvider) {
        this.contentsDone = new CompletableFuture<Void>();
        this.builders = (Map<Identifier, TagBuilder>)Maps.newLinkedHashMap();
        this.pathProvider = output.createRegistryTagsPathProvider(registryKey);
        this.registryKey = registryKey;
        this.parentProvider = parentProvider;
        this.lookupProvider = lookupProvider;
    }
    
    @Override
    public final String getName() {
        return "Tags for " + String.valueOf(this.registryKey.identifier());
    }
    
    protected abstract void addTags(final HolderLookup.Provider p0);
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        record CombinedData<T>(HolderLookup.Provider contents, TagLookup<T> parent) {}
        return this.createContentsProvider().thenApply(provider -> {
            this.contentsDone.complete(null);
            return provider;
        }).thenCombineAsync((CompletionStage<?>)this.parentProvider, (provider, tagLookup) -> new CombinedData(provider, tagLookup), (Executor)Util.backgroundExecutor()).thenCompose(combinedData -> {
            final HolderLookup.RegistryLookup<T> registryLookup = combinedData.contents.lookupOrThrow((ResourceKey<? extends Registry<? extends T>>)this.registryKey);
            final Predicate<Identifier> predicate = identifier -> registryLookup.get(ResourceKey.create((ResourceKey<? extends Registry<Object>>)this.registryKey, identifier)).isPresent();
            final Predicate<Identifier> predicate2 = identifier -> this.builders.containsKey(identifier) || combinedData.parent.contains(TagKey.create((ResourceKey<? extends Registry<T>>)this.registryKey, identifier));
            return CompletableFuture.allOf((CompletableFuture<?>[])this.builders.entrySet().stream().map(entry -> {
                final Identifier identifier2 = entry.getKey();
                final TagBuilder tagBuilder = entry.getValue();
                final List<TagEntry> list = tagBuilder.build();
                final List<TagEntry> list2 = list.stream().filter(tagEntry -> !tagEntry.verifyIfPresent(predicate, predicate1)).toList();
                if (!list2.isEmpty()) {
                    new IllegalArgumentException(String.format(Locale.ROOT, "Couldn't define tag %s as it is missing following references: %s", identifier2, list2.stream().map((Function<? super Object, ?>)Objects::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(","))));
                    throw;
                }
                else {
                    final Path path = this.pathProvider.json(identifier2);
                    return DataProvider.saveStable(output, combinedData.contents, TagFile.CODEC, new TagFile(list, false), path);
                }
            }).toArray(CompletableFuture[]::new));
        });
    }
    
    protected TagBuilder getOrCreateRawBuilder(final TagKey<T> tag) {
        return this.builders.computeIfAbsent(tag.location(), identifier -> TagBuilder.create());
    }
    
    public CompletableFuture<TagLookup<T>> contentsGetter() {
        return this.contentsDone.thenApply(_void -> tagKey -> Optional.ofNullable(this.builders.get(tagKey.location())));
    }
    
    protected CompletableFuture<HolderLookup.Provider> createContentsProvider() {
        return this.lookupProvider.thenApply(provider -> {
            this.builders.clear();
            this.addTags(provider);
            return provider;
        });
    }
    
    @FunctionalInterface
    public interface TagLookup<T> extends Function<TagKey<T>, Optional<TagBuilder>>
    {
        default <T> TagLookup<T> empty() {
            return (TagLookup<T>)(tagKey -> Optional.empty());
        }
        
        default boolean contains(final TagKey<T> key) {
            return this.apply(key).isPresent();
        }
    }
}
