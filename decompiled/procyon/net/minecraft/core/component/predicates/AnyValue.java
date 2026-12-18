// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;

record AnyValue(DataComponentType<?> type) implements DataComponentPredicate {
    @Override
    public boolean matches(final DataComponentGetter componentGetter) {
        return componentGetter.get(this.type) != null;
    }
}
