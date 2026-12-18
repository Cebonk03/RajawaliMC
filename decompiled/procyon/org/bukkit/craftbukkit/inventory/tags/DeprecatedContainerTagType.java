// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.tags;

import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.meta.tags.ItemTagAdapterContext;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import org.bukkit.inventory.meta.tags.ItemTagType;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class DeprecatedContainerTagType<C> implements PersistentDataType<PersistentDataContainer, C>
{
    private final ItemTagType<CustomItemTagContainer, C> deprecated;
    
    DeprecatedContainerTagType(final ItemTagType<CustomItemTagContainer, C> deprecated) {
        this.deprecated = deprecated;
    }
    
    @NotNull
    @Override
    public Class<PersistentDataContainer> getPrimitiveType() {
        return PersistentDataContainer.class;
    }
    
    @NotNull
    @Override
    public Class<C> getComplexType() {
        return this.deprecated.getComplexType();
    }
    
    @NotNull
    @Override
    public PersistentDataContainer toPrimitive(@NotNull final C complex, @NotNull final PersistentDataAdapterContext context) {
        final CustomItemTagContainer deprecated = this.deprecated.toPrimitive(complex, new DeprecatedItemAdapterContext(context));
        Preconditions.checkArgument(deprecated instanceof DeprecatedCustomTagContainer, "Could not wrap deprecated API due to foreign CustomItemTagContainer implementation %s", deprecated.getClass().getSimpleName());
        final DeprecatedCustomTagContainer tagContainer = (DeprecatedCustomTagContainer)deprecated;
        final PersistentDataContainer wrapped = tagContainer.getWrapped();
        Preconditions.checkArgument(wrapped instanceof CraftPersistentDataContainer, "Could not wrap deprecated API due to wrong deprecation wrapper %s", deprecated.getClass().getSimpleName());
        final CraftPersistentDataContainer craftTagContainer = (CraftPersistentDataContainer)wrapped;
        return new CraftPersistentDataContainer(craftTagContainer.getRaw(), craftTagContainer.getDataTagTypeRegistry());
    }
    
    @NotNull
    @Override
    public C fromPrimitive(@NotNull final PersistentDataContainer primitive, @NotNull final PersistentDataAdapterContext context) {
        Preconditions.checkArgument(primitive instanceof CraftPersistentDataContainer, "Could not wrap deprecated API due to foreign PersistentMetadataContainer implementation %s", primitive.getClass().getSimpleName());
        return this.deprecated.fromPrimitive(new DeprecatedCustomTagContainer(primitive), new DeprecatedItemAdapterContext(context));
    }
}
