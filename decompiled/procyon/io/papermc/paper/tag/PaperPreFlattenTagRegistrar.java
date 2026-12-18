// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import com.google.common.collect.Collections2;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import io.papermc.paper.adventure.PaperAdventure;
import com.google.common.base.Preconditions;
import java.util.Collections;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import java.util.Iterator;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import io.papermc.paper.registry.tag.TagKey;
import java.util.HashMap;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.tags.TagLoader;
import java.util.List;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;

@DefaultQualifier(NonNull.class)
public class PaperPreFlattenTagRegistrar<T> implements PaperRegistrar<BootstrapContext>, PreFlattenTagRegistrar<T>
{
    public final Map<Identifier, List<TagLoader.EntryWithSource>> tags;
    private final RegistryKey<T> registryKey;
    private BootstrapContext owner;
    
    public PaperPreFlattenTagRegistrar(final Map<Identifier, List<TagLoader.EntryWithSource>> tags, final TagEventConfig<?, T> config) {
        this.tags = new HashMap<Identifier, List<TagLoader.EntryWithSource>>(tags);
        this.registryKey = config.apiRegistryKey();
    }
    
    @Override
    public void setCurrentContext(final BootstrapContext owner) {
        this.owner = owner;
    }
    
    @Override
    public RegistryKey<T> registryKey() {
        return this.registryKey;
    }
    
    @Override
    public Map<TagKey<T>, Collection<TagEntry<T>>> getAllTags() {
        final ImmutableMap.Builder<TagKey<T>, Collection<TagEntry<T>>> builder = ImmutableMap.builderWithExpectedSize(this.tags.size());
        for (final Map.Entry<Identifier, List<TagLoader.EntryWithSource>> entry : this.tags.entrySet()) {
            final TagKey<T> key = TagKey.create(this.registryKey, CraftNamespacedKey.fromMinecraft(entry.getKey()));
            builder.put(key, (Collection<TagEntry<T>>)convert(entry.getValue()));
        }
        return builder.build();
    }
    
    private static <T> List<TagEntry<T>> convert(final List<TagLoader.EntryWithSource> nmsEntries) {
        return Collections.unmodifiableList(Lists.transform(nmsEntries, (Function<? super TagLoader.EntryWithSource, ? extends TagEntry<T>>)PaperPreFlattenTagRegistrar::convert));
    }
    
    private static <T> TagEntry<T> convert(final TagLoader.EntryWithSource nmsEntry) {
        return new TagEntryImpl<T>(CraftNamespacedKey.fromMinecraft(nmsEntry.entry().id), nmsEntry.entry().tag, nmsEntry.entry().required);
    }
    
    private TagLoader.EntryWithSource convert(final TagEntry<T> entry) {
        Preconditions.checkState(this.owner != null, (Object)"Owner is not set");
        final Identifier vanilla = PaperAdventure.asVanilla(entry.key());
        net.minecraft.tags.TagEntry nmsEntry;
        if (entry.isTag()) {
            if (entry.isRequired()) {
                nmsEntry = net.minecraft.tags.TagEntry.tag(vanilla);
            }
            else {
                nmsEntry = net.minecraft.tags.TagEntry.optionalTag(vanilla);
            }
        }
        else if (entry.isRequired()) {
            nmsEntry = net.minecraft.tags.TagEntry.element(vanilla);
        }
        else {
            nmsEntry = net.minecraft.tags.TagEntry.optionalElement(vanilla);
        }
        return new TagLoader.EntryWithSource(nmsEntry, this.owner.getPluginMeta().getDisplayName());
    }
    
    @Override
    public boolean hasTag(final TagKey<T> tagKey) {
        return this.tags.containsKey(PaperAdventure.asVanilla(tagKey.key()));
    }
    
    private List<TagLoader.EntryWithSource> getNmsTag(final TagKey<T> tagKey, final boolean create) {
        final Identifier vanillaKey = PaperAdventure.asVanilla(tagKey.key());
        List<TagLoader.EntryWithSource> tag = this.tags.get(vanillaKey);
        if (tag == null) {
            if (!create) {
                throw new NoSuchElementException("Tag " + String.valueOf(tagKey) + " is not present");
            }
            tag = this.tags.computeIfAbsent(vanillaKey, k -> new ArrayList());
        }
        return tag;
    }
    
    @Override
    public List<TagEntry<T>> getTag(final TagKey<T> tagKey) {
        return convert(this.getNmsTag(tagKey, false));
    }
    
    @Override
    public void addToTag(final TagKey<T> tagKey, final Collection<TagEntry<T>> entries) {
        final List<TagLoader.EntryWithSource> nmsTag = new ArrayList<TagLoader.EntryWithSource>(this.getNmsTag(tagKey, true));
        for (final TagEntry<T> tagEntry : entries) {
            nmsTag.add(this.convert(tagEntry));
        }
        this.tags.put(PaperAdventure.asVanilla(tagKey.key()), nmsTag);
    }
    
    @Override
    public void setTag(final TagKey<T> tagKey, final Collection<TagEntry<T>> entries) {
        final List<TagLoader.EntryWithSource> newList = List.copyOf((Collection<? extends TagLoader.EntryWithSource>)Collections2.transform(entries, (Function<? super TagEntry<T>, ? extends E>)this::convert));
        this.tags.put(PaperAdventure.asVanilla(tagKey.key()), newList);
    }
}
