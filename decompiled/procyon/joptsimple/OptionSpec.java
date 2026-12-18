// 
// Decompiled by Procyon v0.6.0
// 

package joptsimple;

import java.util.Optional;
import java.util.List;

public interface OptionSpec<V>
{
    List<V> values(final OptionSet p0);
    
    V value(final OptionSet p0);
    
    default Optional<V> valueOptional(final OptionSet detectedOptions) {
        return Optional.ofNullable(this.value(detectedOptions));
    }
    
    List<String> options();
    
    boolean isForHelp();
}
