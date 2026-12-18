/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.tag;

import io.papermc.paper.tag.BaseTag;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

public class EntitySetTag
extends BaseTag<EntityType, EntitySetTag> {
    private static transient /* synthetic */ String QhpJULVwoq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EntitySetTag(@NotNull NamespacedKey key, @NotNull Predicate<EntityType> filter) {
        super(EntityType.class, key, filter);
    }

    public EntitySetTag(@NotNull NamespacedKey key, EntityType ... values) {
        super(EntityType.class, key, (Keyed[])values);
    }

    public EntitySetTag(@NotNull NamespacedKey key, @NotNull Collection<EntityType> values) {
        super(EntityType.class, key, values);
    }

    public EntitySetTag(@NotNull NamespacedKey key, @NotNull Collection<EntityType> values, Predicate<EntityType> ... globalPredicates) {
        super(EntityType.class, key, values, globalPredicates);
    }

    @Override
    @NotNull
    protected Set<EntityType> getAllPossibleValues() {
        return Stream.of(EntityType.values()).collect(Collectors.toSet());
    }

    @Override
    @NotNull
    protected String getName(@NotNull EntityType value) {
        return value.name();
    }
}

