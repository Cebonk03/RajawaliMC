// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import net.kyori.option.value.ValueType;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface Option<V>
{
    @Deprecated
    default Option<Boolean> booleanOption(final String id, final boolean defaultValue) {
        return OptionSchema.globalSchema().booleanOption(id, defaultValue);
    }
    
    @Deprecated
    default <E extends Enum<E>> Option<E> enumOption(final String id, final Class<E> enumClazz, final E defaultValue) {
        return OptionSchema.globalSchema().enumOption(id, enumClazz, defaultValue);
    }
    
    String id();
    
    @Deprecated
    default Class<V> type() {
        return this.valueType().type();
    }
    
    ValueType<V> valueType();
    
    V defaultValue();
}
