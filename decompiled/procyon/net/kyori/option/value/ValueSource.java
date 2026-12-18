// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option.value;

import net.kyori.option.Option;

@FunctionalInterface
public interface ValueSource
{
    default ValueSource environmentVariable() {
        return environmentVariable("");
    }
    
    default ValueSource environmentVariable(final String prefix) {
        return (ValueSource)new ValueSources.EnvironmentVariable(prefix);
    }
    
    default ValueSource systemProperty() {
        return systemProperty("");
    }
    
    default ValueSource systemProperty(final String prefix) {
        return (ValueSource)new ValueSources.SystemProperty(prefix);
    }
    
     <T> T value(final Option<T> option);
}
