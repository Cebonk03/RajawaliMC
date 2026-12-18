// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import java.util.Set;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface OptionSchema
{
    default Mutable globalSchema() {
        return OptionSchemaImpl.Instances.GLOBAL;
    }
    
    default Mutable childSchema(final OptionSchema schema) {
        OptionSchemaImpl impl;
        if (schema instanceof OptionSchemaImpl.MutableImpl) {
            impl = (OptionSchemaImpl)((Mutable)schema).frozenView();
        }
        else {
            impl = (OptionSchemaImpl)schema;
        }
        return new OptionSchemaImpl(Objects.requireNonNull(impl, "impl")).new MutableImpl();
    }
    
    default Mutable emptySchema() {
        return new OptionSchemaImpl(null).new MutableImpl();
    }
    
    Set<Option<?>> knownOptions();
    
    boolean has(final Option<?> option);
    
    OptionState.Builder stateBuilder();
    
    OptionState.VersionedBuilder versionedStateBuilder();
    
    OptionState emptyState();
    
    @ApiStatus.NonExtendable
    public interface Mutable extends OptionSchema
    {
        Option<String> stringOption(final String id, final String defaultValue);
        
        Option<Boolean> booleanOption(final String id, final boolean defaultValue);
        
        Option<Integer> intOption(final String id, final int defaultValue);
        
        Option<Double> doubleOption(final String id, final double defaultValue);
        
         <E extends Enum<E>> Option<E> enumOption(final String id, final Class<E> enumClazz, final E defaultValue);
        
        OptionSchema frozenView();
    }
}
