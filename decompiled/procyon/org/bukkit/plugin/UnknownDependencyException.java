// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.jetbrains.annotations.NotNull;
import java.util.Collection;

public class UnknownDependencyException extends RuntimeException
{
    private static final long serialVersionUID = 5721389371901775895L;
    
    public UnknownDependencyException(final Throwable throwable) {
        super(throwable);
    }
    
    public UnknownDependencyException(final String message) {
        super(message);
    }
    
    public UnknownDependencyException(final Throwable throwable, final String message) {
        super(message, throwable);
    }
    
    public UnknownDependencyException() {
    }
    
    public UnknownDependencyException(@NotNull final Collection<String> missingDependencies, @NotNull final String pluginName) {
        this("Unknown/missing dependency plugins: [" + String.join(", ", missingDependencies) + "]. Please download and install these plugins to run '" + pluginName + "'.");
    }
}
