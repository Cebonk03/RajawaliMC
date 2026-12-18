/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.resolver;

import java.util.Map;
import java.util.Objects;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.MappableResolver;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class MapTagResolver
implements TagResolver.WithoutArguments,
MappableResolver {
    private final Map<String, ? extends Tag> tagMap;
    private static transient /* synthetic */ String qiluafFiQy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    MapTagResolver(@NotNull Map<String, ? extends Tag> placeholderMap) {
        this.tagMap = placeholderMap;
    }

    @Override
    @Nullable
    public Tag resolve(@NotNull String name) {
        return this.tagMap.get(name);
    }

    @Override
    public boolean has(@NotNull String name) {
        return this.tagMap.containsKey(name);
    }

    @Override
    public boolean contributeToMap(@NotNull Map<String, Tag> map) {
        map.putAll(this.tagMap);
        return true;
    }

    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MapTagResolver)) {
            return false;
        }
        MapTagResolver that = (MapTagResolver)other;
        return Objects.equals(this.tagMap, that.tagMap);
    }

    public int hashCode() {
        return Objects.hash(this.tagMap);
    }
}

