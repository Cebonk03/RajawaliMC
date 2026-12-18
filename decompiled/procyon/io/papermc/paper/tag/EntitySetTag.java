// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Set;
import java.util.Collection;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;

public class EntitySetTag extends BaseTag<EntityType, EntitySetTag>
{
    public EntitySetTag(@NotNull final NamespacedKey key, @NotNull final Predicate<EntityType> filter) {
        super(EntityType.class, key, filter);
    }
    
    public EntitySetTag(@NotNull final NamespacedKey key, @NotNull final EntityType... values) {
        super(EntityType.class, key, values);
    }
    
    public EntitySetTag(@NotNull final NamespacedKey key, @NotNull final Collection<EntityType> values) {
        super(EntityType.class, key, values);
    }
    
    public EntitySetTag(@NotNull final NamespacedKey key, @NotNull final Collection<EntityType> values, @NotNull final Predicate<EntityType>... globalPredicates) {
        super(EntityType.class, key, values, globalPredicates);
    }
    
    @NotNull
    @Override
    protected Set<EntityType> getAllPossibleValues() {
        return Stream.of(EntityType.values()).collect((Collector<? super EntityType, ?, Set<EntityType>>)Collectors.toSet());
    }
    
    @NotNull
    @Override
    protected String getName(@NotNull final EntityType value) {
        return value.name();
    }
}
