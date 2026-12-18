/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.tag;

import com.google.common.collect.Collections2;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.PostFlattenTagRegistrar;
import io.papermc.paper.tag.TagEventConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public class PaperPostFlattenTagRegistrar<M, T>
implements PaperRegistrar<BootstrapContext>,
PostFlattenTagRegistrar<T> {
    public final Map<Identifier, List<M>> tags;
    private final Function<Identifier, Optional<? extends M>> fromIdConverter;
    private final Function<M, Identifier> toIdConverter;
    private final RegistryKey<T> registryKey;
    private static transient /* synthetic */ String grunGdeVRj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPostFlattenTagRegistrar(Map<Identifier, List<M>> tags, TagEventConfig<M, T> config) {
        this.tags = tags;
        this.fromIdConverter = config.fromIdConverter();
        this.toIdConverter = config.toIdConverter();
        this.registryKey = config.apiRegistryKey();
    }

    @Override
    public void setCurrentContext(@Nullable BootstrapContext owner) {
    }

    @Override
    public RegistryKey<T> registryKey() {
        return this.registryKey;
    }

    @Override
    public Map<TagKey<T>, Collection<TypedKey<T>>> getAllTags() {
        ImmutableMap.Builder<TagKey<T>, List<TypedKey<T>>> tags = ImmutableMap.builderWithExpectedSize(this.tags.size());
        for (Map.Entry<Identifier, List<M>> entry : this.tags.entrySet()) {
            TagKey<T> key = TagKey.create(this.registryKey, CraftNamespacedKey.fromMinecraft(entry.getKey()));
            tags.put(key, this.convert(entry.getValue()));
        }
        return tags.build();
    }

    private List<TypedKey<T>> convert(List<M> nms) {
        return Collections.unmodifiableList(Lists.transform(nms, m -> this.convert(this.toIdConverter.apply(m))));
    }

    private TypedKey<T> convert(Identifier location) {
        return TypedKey.create(this.registryKey, CraftNamespacedKey.fromMinecraft(location));
    }

    private M convert(TypedKey<T> key) {
        Optional<M> optional = this.fromIdConverter.apply(PaperAdventure.asVanilla(key.key()));
        if (optional.isEmpty()) {
            throw new IllegalArgumentException(String.valueOf(key) + " doesn't exist");
        }
        return optional.get();
    }

    @Override
    public boolean hasTag(TagKey<T> tagKey) {
        return this.tags.containsKey(PaperAdventure.asVanilla(tagKey.key()));
    }

    private List<M> getNmsTag(TagKey<T> tagKey, boolean create) {
        Identifier vanillaKey = PaperAdventure.asVanilla(tagKey.key());
        List tag = this.tags.get(vanillaKey);
        if (tag == null) {
            if (create) {
                tag = this.tags.computeIfAbsent(vanillaKey, k -> new ArrayList());
            } else {
                throw new NoSuchElementException("Tag " + String.valueOf(tagKey) + " is not present");
            }
        }
        return tag;
    }

    @Override
    public Collection<TypedKey<T>> getTag(TagKey<T> tagKey) {
        return this.convert(this.getNmsTag(tagKey, false));
    }

    @Override
    public void addToTag(TagKey<T> tagKey, Collection<TypedKey<T>> values) {
        ArrayList<M> nmsTag = new ArrayList<M>(this.getNmsTag(tagKey, true));
        for (TypedKey<T> key : values) {
            nmsTag.add(this.convert(key));
        }
        this.tags.put(PaperAdventure.asVanilla(tagKey.key()), nmsTag);
    }

    @Override
    public void setTag(TagKey<T> tagKey, Collection<TypedKey<T>> values) {
        List newList = List.copyOf(Collections2.transform(values, this::convert));
        this.tags.put(PaperAdventure.asVanilla(tagKey.key()), newList);
    }
}

