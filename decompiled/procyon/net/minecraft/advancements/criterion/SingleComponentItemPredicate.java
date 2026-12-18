// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.predicates.DataComponentPredicate;

public interface SingleComponentItemPredicate<T> extends DataComponentPredicate
{
    default boolean matches(final DataComponentGetter componentGetter) {
        final T object = componentGetter.get(this.componentType());
        return object != null && this.matches(object);
    }
    
    DataComponentType<T> componentType();
    
    boolean matches(final T p0);
}
