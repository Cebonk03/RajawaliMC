// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.HolderGetter;
import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.stream.Stream;
import java.util.Optional;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder;
import java.util.function.BiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.util.DependencySorter;
import io.papermc.paper.tag.PaperTagListenerManager;
import io.papermc.paper.tag.TagEventConfig;
import java.util.SequencedSet;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.LinkedHashSet;
import com.mojang.datafixers.util.Either;
import com.google.gson.JsonElement;
import java.io.Reader;
import java.util.Iterator;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.FileToIdConverter;
import java.util.HashMap;
import java.util.List;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public class TagLoader<T>
{
    private static final Logger LOGGER;
    final ElementLookup<T> elementLookup;
    private final String directory;
    
    public TagLoader(final ElementLookup<T> elementLookup, final String directory) {
        this.elementLookup = elementLookup;
        this.directory = directory;
    }
    
    public Map<Identifier, List<EntryWithSource>> load(final ResourceManager resourceManager) {
        final Map<Identifier, List<EntryWithSource>> map = new HashMap<Identifier, List<EntryWithSource>>();
        final FileToIdConverter fileToIdConverter = FileToIdConverter.json(this.directory);
        for (final Map.Entry<Identifier, List<Resource>> entry : fileToIdConverter.listMatchingResourceStacks(resourceManager).entrySet()) {
            final Identifier identifier = entry.getKey();
            final Identifier identifier2 = fileToIdConverter.fileToId(identifier);
            for (final Resource resource : entry.getValue()) {
                try (final Reader reader = resource.openAsReader()) {
                    final JsonElement jsonElement = StrictJsonParser.parse(reader);
                    final List<EntryWithSource> list = map.computeIfAbsent(identifier2, path -> new ArrayList());
                    final TagFile tagFile = TagFile.CODEC.parse(new Dynamic<Object>((DynamicOps<Object>)JsonOps.INSTANCE, jsonElement)).getOrThrow();
                    if (tagFile.replace()) {
                        list.clear();
                    }
                    final String string = resource.sourcePackId();
                    tagFile.entries().forEach(entry1 -> list.add(new EntryWithSource(entry1, string)));
                    if (reader == null) {
                        continue;
                    }
                }
                catch (final Exception var17) {
                    TagLoader.LOGGER.error("Couldn't read tag list {} from {} in data pack {}", identifier2, identifier, resource.sourcePackId(), var17);
                }
            }
        }
        return map;
    }
    
    private Either<List<EntryWithSource>, List<T>> tryBuildTag(final TagEntry.Lookup<T> lookup, final List<EntryWithSource> entries) {
        final SequencedSet<T> set = new LinkedHashSet<T>();
        final List<EntryWithSource> list = new ArrayList<EntryWithSource>();
        for (final EntryWithSource entryWithSource : entries) {
            final TagEntry entry = entryWithSource.entry();
            final SequencedSet<T> obj = set;
            Objects.requireNonNull((LinkedHashSet)obj);
            if (!entry.build(lookup, (Consumer<T>)obj::add)) {
                list.add(entryWithSource);
            }
        }
        return (Either<List<EntryWithSource>, List<T>>)(list.isEmpty() ? Either.right(List.copyOf((Collection<?>)set)) : Either.left(list));
    }
    
    public Map<Identifier, List<T>> build(Map<Identifier, List<EntryWithSource>> builders, final TagEventConfig<T, ?> eventConfig) {
        builders = PaperTagListenerManager.INSTANCE.firePreFlattenEvent(builders, eventConfig);
        final Map<Identifier, List<T>> map = new HashMap<Identifier, List<T>>();
        final TagEntry.Lookup<T> lookup = new TagEntry.Lookup<T>() {
            @Override
            public T element(final Identifier id, final boolean required) {
                return (T)TagLoader.this.elementLookup.get(id, required).orElse(null);
            }
            
            @Override
            public Collection<T> tag(final Identifier id) {
                return map.get(id);
            }
        };
        final DependencySorter<Identifier, SortingEntry> dependencySorter = new DependencySorter<Identifier, SortingEntry>();
        builders.forEach((path, entries) -> dependencySorter.addEntry(path, new SortingEntry(entries)));
        dependencySorter.orderByDependencies((path, sortingEntry) -> this.tryBuildTag(lookup, sortingEntry.entries).ifLeft(list -> TagLoader.LOGGER.error("Couldn't load tag {} as it is missing following references: {}", path, list.stream().map(Objects::toString).collect(Collectors.joining(", ")))).ifRight(list -> map.put(path, list)));
        return PaperTagListenerManager.INSTANCE.firePostFlattenEvent(map, eventConfig);
    }
    
    public static <T> void loadTagsFromNetwork(final TagNetworkSerialization.NetworkPayload payload, final WritableRegistry<T> registry) {
        final Map<TagKey<T>, List<Holder<T>>> tags = payload.resolve(registry).tags;
        Objects.requireNonNull(registry);
        tags.forEach(registry::bindTag);
    }
    
    public static List<Registry.PendingTags<?>> loadTagsForExistingRegistries(final ResourceManager resourceManager, final RegistryAccess registryAccess) {
        return loadTagsForExistingRegistries(resourceManager, registryAccess, ReloadableRegistrarEvent.Cause.INITIAL);
    }
    
    public static List<Registry.PendingTags<?>> loadTagsForExistingRegistries(final ResourceManager resourceManager, final RegistryAccess registryAccess, final ReloadableRegistrarEvent.Cause cause) {
        return registryAccess.registries().map(registryEntry -> loadPendingTags(resourceManager, registryEntry.value(), cause)).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, List<Registry.PendingTags<?>>>)Collectors.toUnmodifiableList());
    }
    
    public static <T> void loadTagsForRegistry(final ResourceManager resourceManager, final WritableRegistry<T> registry) {
        loadTagsForRegistry(resourceManager, registry, ReloadableRegistrarEvent.Cause.INITIAL);
    }
    
    public static <T> void loadTagsForRegistry(final ResourceManager resourceManager, final WritableRegistry<T> registry, final ReloadableRegistrarEvent.Cause cause) {
        final ResourceKey<? extends Registry<T>> resourceKey = (ResourceKey<? extends Registry<T>>)registry.key();
        final TagLoader<Holder<T>> tagLoader = new TagLoader<Holder<T>>(ElementLookup.fromWritableRegistry(registry), Registries.tagsDirPath(resourceKey));
        tagLoader.build(tagLoader.load(resourceManager), PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause)).forEach((identifier, list) -> registry.bindTag(TagKey.create((ResourceKey<? extends Registry<Object>>)resourceKey, identifier), list));
    }
    
    private static <T> Map<TagKey<T>, List<Holder<T>>> wrapTags(final ResourceKey<? extends Registry<T>> registryKey, final Map<Identifier, List<Holder<T>>> tags) {
        return tags.entrySet().stream().collect(Collectors.toUnmodifiableMap(entry -> TagKey.create((ResourceKey<? extends Registry<Object>>)registryKey, (Identifier)entry.getKey()), (Function<? super Object, ? extends List<Holder<T>>>)Map.Entry::getValue));
    }
    
    private static <T> Optional<Registry.PendingTags<T>> loadPendingTags(final ResourceManager resourceManager, final Registry<T> registry, final ReloadableRegistrarEvent.Cause cause) {
        final ResourceKey<? extends Registry<T>> resourceKey = registry.key();
        final TagLoader<Holder<T>> tagLoader = new TagLoader<Holder<T>>((ElementLookup<Holder<T>>)ElementLookup.fromFrozenRegistry(registry), Registries.tagsDirPath(resourceKey));
        final LoadResult<T> loadResult = new LoadResult<T>(resourceKey, (Map<TagKey<T>, List<Holder<T>>>)wrapTags((ResourceKey<? extends Registry<T>>)registry.key(), (Map<Identifier, List<Holder<T>>>)tagLoader.build(tagLoader.load(resourceManager), PaperTagListenerManager.INSTANCE.createEventConfig(registry, cause))));
        return loadResult.tags().isEmpty() ? Optional.empty() : Optional.of(registry.prepareTagReload(loadResult));
    }
    
    public static List<HolderLookup.RegistryLookup<?>> buildUpdatedLookups(final RegistryAccess.Frozen registry, final List<Registry.PendingTags<?>> tags) {
        final List<HolderLookup.RegistryLookup<?>> list = new ArrayList<HolderLookup.RegistryLookup<?>>();
        registry.registries().forEach(registryEntry -> {
            final Registry.PendingTags<?> pendingTags = findTagsForRegistry(tags, registryEntry.key());
            list.add((pendingTags != null) ? pendingTags.lookup() : registryEntry.value());
            return;
        });
        return list;
    }
    
    private static Registry.PendingTags<?> findTagsForRegistry(final List<Registry.PendingTags<?>> tags, final ResourceKey<? extends Registry<?>> registryKey) {
        for (final Registry.PendingTags<?> pendingTags : tags) {
            if (pendingTags.key() == registryKey) {
                return pendingTags;
            }
        }
        return null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public interface ElementLookup<T>
    {
        Optional<? extends T> get(final Identifier p0, final boolean p1);
        
        default <T> ElementLookup<? extends Holder<T>> fromFrozenRegistry(final Registry<T> registry) {
            return (id, required) -> registry.get(id);
        }
        
        default <T> ElementLookup<Holder<T>> fromWritableRegistry(final WritableRegistry<T> registry) {
            final HolderGetter<T> holderGetter = registry.createRegistrationLookup();
            return (id, required) -> (required ? holderGetter : registry).get(ResourceKey.create((ResourceKey<? extends Registry<Object>>)registry.key(), id));
        }
    }
    
    record EntryWithSource(TagEntry entry, String source) {
        @Override
        public String toString() {
            return String.valueOf(this.entry) + " (from " + this.source;
        }
    }
    
    record LoadResult<T>(ResourceKey<? extends Registry<T>> key, Map<TagKey<T>, List<Holder<T>>> tags) {}
    
    record SortingEntry(List<EntryWithSource> entries) implements DependencySorter.Entry<Identifier> {
        @Override
        public void visitRequiredDependencies(final Consumer<Identifier> visitor) {
            this.entries.forEach(entry -> entry.entry.visitRequiredDependencies(visitor));
        }
        
        @Override
        public void visitOptionalDependencies(final Consumer<Identifier> visitor) {
            this.entries.forEach(entry -> entry.entry.visitOptionalDependencies(visitor));
        }
    }
}
