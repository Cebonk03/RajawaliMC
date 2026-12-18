// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import java.util.function.Consumer;
import net.kyori.option.value.ValueSource;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface OptionState
{
    @Deprecated
    default OptionState emptyOptionState() {
        return OptionSchema.globalSchema().emptyState();
    }
    
    @Deprecated
    default Builder optionState() {
        return OptionSchema.globalSchema().stateBuilder();
    }
    
    @Deprecated
    default VersionedBuilder versionedOptionState() {
        return OptionSchema.globalSchema().versionedStateBuilder();
    }
    
    OptionSchema schema();
    
    boolean has(final Option<?> option);
    
     <V> V value(final Option<V> option);
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
         <V> Builder value(final Option<V> option, final V value);
        
        Builder values(final OptionState existing);
        
        Builder values(final ValueSource source);
        
        OptionState build();
    }
    
    @ApiStatus.NonExtendable
    public interface VersionedBuilder
    {
        VersionedBuilder version(final int version, final Consumer<Builder> versionBuilder);
        
        OptionState.Versioned build();
    }
}
